package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.List;

public interface WorkspacesListener {
    void onWorkspacesChanged(List<Workspace> workspaces);
}
