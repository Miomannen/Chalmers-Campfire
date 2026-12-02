package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;

/**
 * Controller for the workspace list.
 * Selects the clicked workspace in the {@link Model} and shows its channels in the {@link ChannelListDisplay}.
 */
public class WorkspaceController implements WorkspaceViewListener {
    private final Model model;
    private final ChannelListDisplay channelList;

    public WorkspaceController(Model model, ChannelListDisplay channelList) {
        this.model = model;
        this.channelList = channelList;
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
    }
}
