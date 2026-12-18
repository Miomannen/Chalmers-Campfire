package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.DirectMessageChatDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageRow;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileMessageDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for the direct messages under a workspace's channels: the people you have direct messages with in
 * that workspace ({@link DirectMessageListDisplay}). Choosing someone, or "Message" on someone's profile
 * ({@link ProfileMessageDisplay}), opens the direct message in the active workspace in the chat
 * ({@link DirectMessageChatDisplay}), without tabs, since it only concerns this workspace.
 * The gathered direct messages, with a tab per workspace, are {@link DirectMessageController}'s.
 */
public class WorkspaceDirectMessageController implements WorkspaceViewListener {
    private final Model model;
    private final DirectMessageListDisplay list;
    private final DirectMessageChatDisplay chat;
    // The people last shown, by id, so a click in the list can be found again.
    private final Map<String, Account> shown = new HashMap<>();
    // The person whose direct message is open here, or null.
    private Account openPerson;

    public WorkspaceDirectMessageController(Model model, DirectMessageListDisplay list, DirectMessageChatDisplay chat,
                                            ProfileMessageDisplay profile) {
        this.model = model;
        this.list = list;
        this.chat = chat;
        list.setOnOpenDirectMessage(id -> open(shown.get(id)));
        profile.setOnMessage(this::message);
        showPeople(model.getActiveWorkspace());
    }

    /** Another workspace has its own direct messages, and none of them is open. Read from the given workspace,
     * so it doesn't matter if the model has been told about it yet. */
    @Override
    public void updateWorkspaceChoice(Workspace workspace) {
        if (workspace == null) {
            return;
        }
        openPerson = null;
        showPeople(workspace);
    }

    // From someone's profile, e.g. in the member list. Only someone else in the active workspace.
    private void message(Profile profile) {
        if (model.canMessage(profile)) {
            model.accountOf(profile).ifPresent(this::open);
        }
    }

    private void open(Account person) {
        if (person == null) {
            return;
        }
        Workspace workspace = model.getActiveWorkspace();
        DirectMessage directMessage = model.openDirectMessage(person, workspace);
        openPerson = person;
        chat.showDirectMessage(person.getProfile(workspace).getName(), directMessage.getChatlog(), List.of(),
                workspace.getId());
        showPeople(workspace);
    }

    // A started direct message shows up in the list, and the open one is selected.
    private void showPeople(Workspace workspace) {
        List<Account> people = model.getDirectMessageContactsIn(workspace);
        shown.clear();
        people.forEach(person -> shown.put(person.getId(), person));
        list.showDirectMessages(people.stream().map(person -> new DirectMessageRow(person.getId(), person.getName())).toList(),
                openPerson == null ? null : openPerson.getId());
    }
}
