package dev.mustackable.forgettostagemenot

import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vcs.CheckinProjectPanel
import com.intellij.openapi.vcs.FileStatus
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

        if (GitRepositoryManager.getInstance(project).repositories.isEmpty()) {
            return ReturnResult.COMMIT
        }

        if (!GitVcsApplicationSettings.getInstance().isStagingAreaEnabled) {
            return ReturnResult.COMMIT
        }

        var stageTracker = GitStageTracker.getInstance(project)
        var stageTrackerState = stageTracker.state;

        val hasStagedChanges = stageTrackerState.rootStates.values.any({ state ->
            state.hasStagedFiles()
        })

        var hasUnstagedChanges = stageTrackerState.rootStates.values.any({state ->
            state.statuses.values.any({ status -> status.getUnStagedStatus() == FileStatus.MODIFIED})
        })

        if (hasStagedChanges && hasUnstagedChanges) {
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