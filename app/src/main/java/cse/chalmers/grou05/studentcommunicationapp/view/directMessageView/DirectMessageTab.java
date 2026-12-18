package cse.chalmers.grou05.studentcommunicationapp.view.directMessageView;

/**
 * One tab above an open direct message: a workspace you share with the person, where you can
 * have a separate direct message with them. Plain text, decided by the controller.
 *
 * @param id the workspace's id, which is reported when the tab is clicked
 */
public record DirectMessageTab(String id, String workspaceName) {}
