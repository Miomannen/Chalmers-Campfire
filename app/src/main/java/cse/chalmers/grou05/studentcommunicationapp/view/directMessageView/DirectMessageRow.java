package cse.chalmers.grou05.studentcommunicationapp.view.directMessageView;

/**
 * One person in the direct message list: their account's id, so that their direct messages can be opened,
 * and their name. Plain text, decided by the controller, so the view only shows it.
 */
public record DirectMessageRow(String id, String name) {}
