package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.HashMap;
import java.util.Map;

public class WorkspaceRegistry implements HandlesWorkspaces{
    Map<String, Workspace> idToWorkspace = new HashMap<>();

    private static void createPlaceHolderWorkspaces(){

    }

}
