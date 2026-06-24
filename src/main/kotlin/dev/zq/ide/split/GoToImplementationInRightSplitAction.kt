package dev.zq.ide.split

import com.intellij.codeInsight.navigation.GotoImplementationHandler
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.fileEditor.OpenFileDescriptor
import com.intellij.openapi.fileEditor.ex.FileEditorManagerEx
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.PopupStep
import com.intellij.openapi.ui.popup.util.BaseListPopupStep
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile

class GoToImplementationInRightSplitAction : DumbAwareAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        val project = event.project
        val editor = event.getData(CommonDataKeys.EDITOR)
        val psiFile = event.getData(CommonDataKeys.PSI_FILE)

        event.presentation.isEnabledAndVisible = project != null && editor != null && psiFile != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val editor = event.getData(CommonDataKeys.EDITOR) ?: return
        val psiFile = event.getData(CommonDataKeys.PSI_FILE) ?: return

        val targets = ReadAction.compute<List<PsiElement>, RuntimeException> {
            resolveTargets(editor, psiFile)
        }

        when (targets.size) {
            0 -> showInfo(project, "No declaration or implementation found at caret.")
            1 -> openInRightSplit(project, targets.first())
            else -> showTargetChooser(project, editor, targets)
        }
    }

    private fun resolveTargets(
        editor: Editor,
        psiFile: PsiFile
    ): List<PsiElement> {
        val gotoData = GotoImplementationHandler().getSourceAndTargetElements(editor, psiFile)
        val implementations = gotoData?.targets
            ?.asSequence()
            ?.filter { it.isValid }
            ?.map { it.navigationElement ?: it }
            ?.distinctBy { elementKey(it) }
            ?.toList()
            .orEmpty()

        if (implementations.isNotEmpty()) {
            return implementations
        }

        val source = gotoData?.source
            ?.takeIf { it.isValid }
            ?.let { it.navigationElement ?: it }

        return listOfNotNull(source)
    }

    private fun showTargetChooser(
        project: Project,
        editor: Editor,
        targets: List<PsiElement>
    ) {
        val step = object : BaseListPopupStep<PsiElement>("Choose Implementation", targets) {
            override fun getTextFor(value: PsiElement): String = present(value)

            override fun onChosen(selectedValue: PsiElement, finalChoice: Boolean): PopupStep<*>? {
                if (finalChoice) {
                    openInRightSplit(project, selectedValue)
                }
                return FINAL_CHOICE
            }
        }

        JBPopupFactory.getInstance()
            .createListPopup(step)
            .showInBestPositionFor(editor)
    }

    private fun openInRightSplit(project: Project, target: PsiElement) {
        val navigationElement = target.navigationElement ?: target
        val virtualFile = navigationElement.containingFile?.virtualFile
        if (virtualFile == null) {
            showInfo(project, "Target has no source file.")
            return
        }

        val offset = navigationElement.textOffset.coerceAtLeast(0)
        val descriptor = OpenFileDescriptor(project, virtualFile, offset)
        val manager = FileEditorManagerEx.getInstanceEx(project)

        runCatching {
            manager.splitters.openInRightSplit(virtualFile, true)
        }

        val openedEditor = manager.openTextEditor(descriptor, true)
        if (openedEditor != null) {
            descriptor.navigateIn(openedEditor)
        } else {
            descriptor.navigate(true)
        }
    }

    private fun showInfo(project: Project, message: String) {
        com.intellij.openapi.ui.Messages.showInfoMessage(project, message, "Go to Implementation in Right Split")
    }

    private fun present(element: PsiElement): String {
        val navigationElement = element.navigationElement ?: element
        val containingFile = navigationElement.containingFile
        val fileName = containingFile?.name ?: "unknown file"
        val elementText = navigationElement.text
            ?.lineSequence()
            ?.firstOrNull()
            ?.trim()
            ?.take(120)
            ?.takeIf { it.isNotBlank() }

        return if (elementText == null) fileName else "$elementText  —  $fileName"
    }

    private fun elementKey(element: PsiElement): String {
        val navigationElement = element.navigationElement ?: element
        val filePath = navigationElement.containingFile?.virtualFile?.path ?: "<no-file>"
        return "$filePath:${navigationElement.textOffset}"
    }
}
