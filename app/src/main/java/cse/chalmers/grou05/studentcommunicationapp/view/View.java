package cse.chalmers.grou05.studentcommunicationapp.view;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ChatWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class View extends StackPane {
    Model model;
    StackPane layout;
    WorkspaceView workspaceView = new WorkspaceView();
    ChannelView channelView = new ChannelView();
    ChatWindow chatView = new ChatWindow();

    public View(Model model){
        this.model = model;

        HBox mainLayout = new HBox();
        mainLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        mainLayout.setPadding(new Insets(10));
        mainLayout.setSpacing(10);
        chatView.setMaxWidth(Double.MAX_VALUE);
        chatView.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(chatView, Priority.ALWAYS);

        mainLayout.getChildren().addAll(workspaceView, channelView, chatView);
        this.getChildren().addAll( mainLayout);
    }
}
