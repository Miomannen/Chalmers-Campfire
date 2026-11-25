package cse.chalmers.grou05.studentcommunicationapp.view;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ChatWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.TextWritingWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class View extends StackPane {
    WorkspaceView workspaceView = new WorkspaceView();
    ChannelView channelView = new ChannelView();
    ChatWindow chatView;

    public View(ChatLog log){
        this.chatView = new ChatWindow(log);

        HBox mainLayout = new HBox();
        mainLayout.setPadding(new Insets(10));
        mainLayout.setSpacing(10);
        mainLayout.getChildren().addAll(workspaceView, channelView, chatView);
        this.getChildren().addAll( mainLayout);
    }

    public TextWritingWindow getTextWritingWindow() {
        return chatView.getTextWritingWindow();
    }

}
