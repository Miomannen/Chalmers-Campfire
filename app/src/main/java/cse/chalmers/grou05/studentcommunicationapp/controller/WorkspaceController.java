package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.WorkspaceSummaryDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;

/**
 * Controller for the workspace list.
 * Selects the clicked workspace in the {@link Model}, shows its channels in the {@link ChannelListDisplay}
 * and its name and your profile in it in the {@link WorkspaceSummaryDisplay}.
 */
public class WorkspaceController implements WorkspaceViewListener {
    private final Model model;
    private final ChannelListDisplay channelList;
    private final WorkspaceSummaryDisplay summary;

    public WorkspaceController(Model model, ChannelListDisplay channelList, WorkspaceSummaryDisplay summary) {
        this.model = model;
        this.channelList = channelList;
        this.summary = summary;
    }

    @Override
    public void updateWorkspaceChoice(Workspace workspace) {
        // null when nothing is selected in the list.
        if (workspace == null) {
            return;
        }
        // The model must change first, showChannels selects a channel in the active workspace.
        model.selectWorkspace(workspace);
        channelList.showChannels(model.getAccessibleChannels(), model.getLastChannel().orElse(null));
        // Every workspace has its own profile, so the profile changes with the workspace.
        summary.showWorkspace(workspace.getName(), model.getActiveProfile());
    }
}
