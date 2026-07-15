package dev.mustackable.forgettostagemenot

import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vcs.CheckinProjectPanel
import com.intellij.openapi.vcs.changes.CommitContext
import com.intellij.openapi.vcs.checkin.CheckinHandler
import com.intellij.openapi.vcs.checkin.CheckinHandlerFactory
import git4idea.config.GitVcsApplicationSettings
import git4idea.index.GitStageTracker
import git4idea.repo.GitRepositoryManager

class UnstagedWarningCheckinHandlerFactory : CheckinHandlerFactory() {
    override fun createHandler(panel: CheckinProjectPanel, commitContext: CommitContext): CheckinHandler {
        return UnstagedWarningCheckinHandler(panel)
    }
}

class UnstagedWarningCheckinHandler(private val panel: CheckinProjectPanel) : CheckinHandler() {

    override fun beforeCheckin(): ReturnResult {
        val project = panel.project

        val gitRepositoryManager = GitRepositoryManager.getInstance(project)
        if (gitRepositoryManager.repositories.isEmpty()) {
            return ReturnResult.COMMIT
        }

        val isStagingEnabled = GitVcsApplicationSettings.getInstance().isStagingAreaEnabled
        if (!isStagingEnabled) {
            return ReturnResult.COMMIT
        }

        val stageTracker = GitStageTracker.getInstance(project)

        val hasUnstagedChanges = !stageTracker.state.changedRoots.isEmpty() && stageTracker.state.stagedRoots.isNotEmpty()

        if (hasUnstagedChanges) {
            val response = Messages.showYesNoDialog(
                project,
                "You have unstaged changes in your workspace. Are you sure you want to commit without staging them?",
                "Unstaged Changes Detected",
                "Yes, Commit Anyway", // YES button
                "No, Good Catch!",     // NO button
                Messages.getWarningIcon()
            )

            if (response == Messages.NO) {
                return ReturnResult.CANCEL
            }
        }

        return ReturnResult.COMMIT
    }
}