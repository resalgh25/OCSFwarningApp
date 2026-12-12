package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;

import java.io.IOException;

public class PrimaryController {

	@FXML
	private TextField hostField;

	@FXML
	private TextField portField;

	@FXML
	private Button connectButton;

	@FXML
	private Label playerLabel;

	@FXML
	private Label turnLabel;

	@FXML
	private Label statusLabel;

	@FXML
	private GridPane boardGrid;

	private final Button[][] buttons = new Button[3][3];

	private SimpleClient client;
	private String mySymbol;
	private boolean myTurn = false;

	@FXML
	private void initialize() {

		EventBus.getDefault().register(this);

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {

				Button button = new Button("");

				button.setPrefSize(80, 80);

				button.setStyle(
						"-fx-font-size: 30px;" +
								"-fx-font-weight: bold;" +
								"-fx-background-color: white;" +
								"-fx-border-color: #b0b0b0;" +
								"-fx-border-radius: 5;"
				);

				final int row = i;
				final int col = j;

				button.setOnAction(
						event -> sendMove(row, col)
				);

				buttons[i][j] = button;

				boardGrid.add(button, j, i);
			}
		}

		boardGrid.setDisable(true);
	}

	@FXML
	private void connectToServer() {

		try {
			String host = hostField.getText().trim();
			int port = Integer.parseInt(
					portField.getText().trim()
			);

			if (host.isEmpty() || port < 1 || port > 65535) {
				statusLabel.setText("Invalid host or port.");
				return;
			}

			client = SimpleClient.getClient(host, port);

			client.openConnection();

			client.sendToServer(new GameMessage("JOIN"));

			statusLabel.setText("Connected to server.");

			connectButton.setDisable(true);
			hostField.setDisable(true);
			portField.setDisable(true);

		} catch (NumberFormatException e) {

			statusLabel.setText("Invalid port number.");

		} catch (IOException e) {

			statusLabel.setText("Connection failed.");

			if (client != null && client.isConnected()) {
				try {
					client.closeConnection();
				} catch (IOException ignored) {
				}
			}
		}
	}

	private void sendMove(int row, int col) {

		if (!myTurn || !buttons[row][col].getText().isEmpty()) {
			return;
		}

		GameMessage message = new GameMessage("MOVE");

		message.setRow(row);
		message.setCol(col);

		try {
			client.sendToServer(message);

			myTurn = false;
			boardGrid.setDisable(true);

		} catch (IOException e) {

			statusLabel.setText("Failed to send move.");
		}
	}

	@Subscribe
	public void onGameEvent(il.cshaifasweng.OCSFMediatorExample.client.GameEvent event) {

		Platform.runLater(() -> {

			GameMessage message = event.getMessage();

			switch (message.getType()) {

				case "WAIT":

					statusLabel.setText(message.getText());
					turnLabel.setText("Waiting...");
					boardGrid.setDisable(true);
					break;

				case "START":

					mySymbol = message.getSymbol();

					playerLabel.setText("You are: " + mySymbol);

					statusLabel.setText("Game started!");

					updateBoard(message.getBoard());
					updateTurn(message.getCurrentTurn());
					break;

				case "UPDATE":

					updateBoard(message.getBoard());
					updateTurn(message.getCurrentTurn());
					break;

				case "WIN":

					updateBoard(message.getBoard());

					myTurn = false;
					boardGrid.setDisable(true);

					if (mySymbol.equals(message.getSymbol())) {
						turnLabel.setText("You won!");
					} else {
						turnLabel.setText("You lost!");
					}

					statusLabel.setText(message.getText());
					break;

				case "DRAW":

					updateBoard(message.getBoard());

					myTurn = false;
					boardGrid.setDisable(true);

					turnLabel.setText("Draw!");
					statusLabel.setText(message.getText());
					break;

				case "ERROR":

					statusLabel.setText(message.getText());

					if ("The game is full.".equals(message.getText())) {
						try {
							client.closeConnection();
						} catch (IOException ignored) {
						}

						connectButton.setDisable(false);
						hostField.setDisable(false);
						portField.setDisable(false);
					}
					break;

				case "DISCONNECT":

					myTurn = false;
					mySymbol = null;

					boardGrid.setDisable(true);

					playerLabel.setText("You are: -");
					turnLabel.setText("Waiting...");
					statusLabel.setText(message.getText());

					clearBoard();
					break;
			}
		});
	}

	private void updateBoard(String[][] board) {

		if (board == null) {
			return;
		}

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {

				buttons[i][j].setText(board[i][j]);

				if ("X".equals(board[i][j])) {

					buttons[i][j].setStyle(
							"-fx-font-size: 30px;" +
									"-fx-font-weight: bold;" +
									"-fx-text-fill: #2563eb;"
					);

				} else if ("O".equals(board[i][j])) {

					buttons[i][j].setStyle(
							"-fx-font-size: 30px;" +
									"-fx-font-weight: bold;" +
									"-fx-text-fill: #dc2626;"
					);
				}

				buttons[i][j].setDisable(
						!board[i][j].isEmpty()
				);
			}
		}
	}

	private void updateTurn(String currentTurn) {

		myTurn = mySymbol != null &&
				mySymbol.equals(currentTurn);

		boardGrid.setDisable(!myTurn);

		if (myTurn) {
			turnLabel.setText("Your turn!");
		} else {
			turnLabel.setText("Opponent's turn");
		}
	}

	private void clearBoard() {

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {

				buttons[i][j].setText("");
				buttons[i][j].setDisable(false);

				buttons[i][j].setStyle(
						"-fx-font-size: 30px;" +
								"-fx-font-weight: bold;" +
								"-fx-background-color: white;" +
								"-fx-border-color: #b0b0b0;" +
								"-fx-border-radius: 5;"
				);
			}
		}
	}
}