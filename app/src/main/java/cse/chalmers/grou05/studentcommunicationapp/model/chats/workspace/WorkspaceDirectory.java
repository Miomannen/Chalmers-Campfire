package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.*;

public class WorkspaceDirectory implements HandlesWorkspaces{
    Map<String, Workspace> idToWorkspace = new LinkedHashMap<>();

    private static void createPlaceHolderWorkspaces(){

    }

    @Override
    public void addWorkspace(Workspace workspace) {
        Objects.requireNonNull(workspace, "workspace");
        String id = Objects.requireNonNull(workspace.getId(), "workspace id");
        if (containsWorkspace(id)) {
            throw new IllegalArgumentException("Channel id is already registered: " + id);
        }
        idToWorkspace.put(id, workspace);
    }

    @Override
    public void removeWorkspace(String workspaceId) {
        if(idToWorkspace.get(workspaceId) == null){
            throw new IllegalArgumentException("No workspace with id: " + workspaceId);
        }
        idToWorkspace.remove(workspaceId);
    }

    @Override
    public boolean containsWorkspace(String workspaceId) {
        return idToWorkspace.containsKey(workspaceId);
    }

    @Override
    public Workspace getWorkspace(String workspaceId) {
        return idToWorkspace.get(workspaceId);
    }

    @Override
    public List<Workspace> getWorkspaces() {
        return new ArrayList<>(idToWorkspace.values());
    }

    @Override
    public List<Workspace> searchActiveChannels(String query) {
        String wanted = normalize(Objects.requireNonNull(query, "query"));
        return idToWorkspace.values().stream()
                .filter(workspace -> normalize(workspace.getName()).contains(wanted))
                .toList();
    }

    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    /** Remove once database is implemented **/
    private static void placeholderWorkspaces() {
        Map<String, List<String>> workspaces = new LinkedHashMap<>();
        workspaces.put("Chalmers", List.of("announcements", "general", "buy-and-sell", "housing"));
        workspaces.put("TDA367 Objectoriented Programming Project 2026", List.of("announcements", "general", "questions", "labs", "group-5"));
        workspaces.put("MVE055 Flervariabelsanalys 2026", List.of("meddelanden", "allmänt", "frågor", "dugga-10-12"));
        workspaces.put("IT-sektionen", List.of("info", "allmänt", "nyheter", "it25", "mottagningen26", "styrelsen"));
        workspaces.put("sexIT", List.of("general", "gasque-6-12", "betalningar"));
        workspaces.put("CFFC", List.of("info", "allmänt", "photo-walks", "darkroom"));
        workspaces.put("Chalmers Cortège Committee", List.of("info", "allmänt", "dagen-c"));
        workspaces.put("Chalmers Ballong Corps", List.of("info", "allmänt", "flygning"));
        workspaces.put("CHARM", List.of("info", "allmänt", "företag", "mässan", "projektgruppen"));
        workspaces.put("GasqueK", List.of("info", "general"));
        workspaces.put("Chalmers Studentkår", List.of("info", "motioner", "presidiet"));

        Workspace workspace;
        for(String w: workspaces.keySet()){
            workspace = new Workspace(w, w){}
        }

    }
}
