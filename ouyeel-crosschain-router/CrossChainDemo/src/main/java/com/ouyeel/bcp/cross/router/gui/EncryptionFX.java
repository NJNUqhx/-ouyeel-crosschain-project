package com.ouyeel.bcp.cross.router.gui;


import com.ouyeel.bcp.cross.router.utils.AccountUtil;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * 加密工具
 */
public class EncryptionFX extends Application {

    private TextArea inputArea = new TextArea();
    private TextArea resultArea = new TextArea();

    // 密钥输入控件
    private PasswordField keyFieldHidden = new PasswordField();
    private TextArea keyFieldVisible = new TextArea();
    private Button toggleKeyBtn = new Button("显示密钥");

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f0f0f0;");

        // 输入文本区域
        inputArea.setPromptText("在此输入待加密内容...");
        inputArea.setWrapText(true);
        inputArea.setPrefRowCount(4);

        Button clearInputBtn = createControlButton("清空输入");
        clearInputBtn.setOnAction(e -> inputArea.clear());

        // 密钥输入区域
        keyFieldHidden.setPromptText("在此输入私钥（支持长文本）...");
        keyFieldHidden.setPrefHeight(100);

        keyFieldVisible.setPromptText("在此输入私钥（支持长文本）...");
        keyFieldVisible.setWrapText(true);
        keyFieldVisible.setPrefRowCount(3);
        keyFieldVisible.setVisible(false); // 默认隐藏明文框

        // 密钥切换按钮
        toggleKeyBtn = createControlButton("显示密钥");
        toggleKeyBtn.setOnAction(e -> toggleKeyVisibility());

        // 密钥容器（重叠两个组件）
        StackPane keyStack = new StackPane();
        keyStack.getChildren().addAll(keyFieldHidden, keyFieldVisible);

        // 加密按钮
        Button encryptBtn = createActionButton("执行加密");
        encryptBtn.setOnAction(e -> performEncryption());

        // 结果区域
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefRowCount(8);
        resultArea.setStyle("-fx-font-family: monospace;");

        // 布局组装
        root.getChildren().addAll(
                createTitledPane("待加密内容",
                        createScrollPane(inputArea),
                        new HBox(10, clearInputBtn)),

                createTitledPane("加密私钥",
                        createScrollPane(keyStack),
                        new HBox(10, toggleKeyBtn)),

                encryptBtn,

                createTitledPane("加密结果",
                        createScrollPane(resultArea))
        );

        Scene scene = new Scene(root, 800, 700);
        primaryStage.setTitle("跨链签名工具");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void toggleKeyVisibility() {
        if (keyFieldVisible.isVisible()) {
            keyFieldHidden.setText(keyFieldVisible.getText());
            keyFieldVisible.setVisible(false);
            keyFieldHidden.setVisible(true);
            toggleKeyBtn.setText("显示密钥");
        } else {
            keyFieldVisible.setText(keyFieldHidden.getText());
            keyFieldVisible.setVisible(true);
            keyFieldHidden.setVisible(false);
            toggleKeyBtn.setText("隐藏密钥");
        }
    }

    private void performEncryption() {
        String input = inputArea.getText();
        String key = keyFieldVisible.isVisible() ? keyFieldVisible.getText() : keyFieldHidden.getText();

        byte[] encrypted = AccountUtil.encryptData(key, input);
        String str = AccountUtil.encodeByteArray(encrypted);

        resultArea.setText("加密结果示例：\n"
                + "输入长度：" + input.length() + " 字符\n"
                + "密钥长度：" + key.length() + " 字符\n"
                + "---------------------------------\n"
                + str);
    }

    private ScrollPane createScrollPane(Node node) {
        ScrollPane scroll = new ScrollPane(node);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-padding: 5;");
        return scroll;
    }

    private TitledPane createTitledPane(String title, Node content) {
        TitledPane pane = new TitledPane();
        pane.setText(title);
        pane.setContent(content);
        pane.setCollapsible(false);
        pane.setStyle("-fx-font-size: 14pt; -fx-text-fill: #333;");
        return pane;
    }

    private TitledPane createTitledPane(String title, ScrollPane content, HBox control) {
        VBox container = new VBox(5);
        container.getChildren().addAll(content, control);
        return createTitledPane(title, container);
    }

    private Button createControlButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 14pt; "
                + "-fx-background-color: #2196F3; "
                + "-fx-text-fill: white;");
        btn.setPrefWidth(200);
        return btn;
    }

    private Button createActionButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 14pt; "
                + "-fx-background-color: #2196F3; "
                + "-fx-text-fill: white;");
        btn.setPrefWidth(200);
        return btn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
