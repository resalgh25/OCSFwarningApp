package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;

import java.io.IOException;
import java.util.Random;

public class SimpleServer extends AbstractServer {

	private ConnectionToClient player1;
	private ConnectionToClient player2;

	private String player1Symbol;
	private String player2Symbol;

	private TicTacToeGame game;

	public SimpleServer(int port) {
		super(port);
	}

	@Override
	protected synchronized void handleMessageFromClient(
			Object msg, ConnectionToClient client) {

		if (!(msg instanceof GameMessage)) {
			return;
		}

		GameMessage message = (GameMessage) msg;

		switch (message.getType()) {
			case "JOIN":
				joinGame(client);
				break;

			case "MOVE":
				handleMove(message, client);
				break;

			case "DISCONNECT":
				removePlayer(client);
				break;
		}
	}

	private void joinGame(ConnectionToClient client) {

		if (client == player1 || client == player2) {
			return;
		}

		if (player1 == null) {

			player1 = client;

			GameMessage wait = new GameMessage("WAIT");
			wait.setText("Waiting for another player...");

			sendMessage(player1, wait);

		} else if (player2 == null) {

			player2 = client;
			startGame();

		} else {

			GameMessage error = new GameMessage("ERROR");
			error.setText("The game is full.");

			sendMessage(client, error);
		}
	}

	private void startGame() {

		Random random = new Random();

		player1Symbol = random.nextBoolean() ? "X" : "O";
		player2Symbol = player1Symbol.equals("X") ? "O" : "X";

		game = new TicTacToeGame();

		GameMessage start1 = new GameMessage("START");
		start1.setSymbol(player1Symbol);
		start1.setBoard(game.getBoard());
		start1.setCurrentTurn(game.getCurrentTurn());

		GameMessage start2 = new GameMessage("START");
		start2.setSymbol(player2Symbol);
		start2.setBoard(game.getBoard());
		start2.setCurrentTurn(game.getCurrentTurn());

		sendMessage(player1, start1);
		sendMessage(player2, start2);
	}

	private void handleMove(GameMessage message,
							ConnectionToClient client) {

		if (game == null || game.isGameOver()) {
			sendError(client, "No active game.");
			return;
		}

		String symbol;

		if (client == player1) {
			symbol = player1Symbol;
		} else if (client == player2) {
			symbol = player2Symbol;
		} else {
			sendError(client, "You are not a player.");
			return;
		}

		boolean valid = game.makeMove(
				message.getRow(),
				message.getCol(),
				symbol
		);

		if (!valid) {
			sendError(client, "Invalid move.");
			return;
		}

		GameMessage update;

		if (game.checkWinner(symbol)) {

			update = new GameMessage("WIN");
			update.setSymbol(symbol);
			update.setText(symbol + " wins!");

		} else if (game.isDraw()) {

			update = new GameMessage("DRAW");
			update.setText("It's a draw!");

		} else {

			update = new GameMessage("UPDATE");
		}

		update.setBoard(game.getBoard());
		update.setCurrentTurn(
				game.isGameOver() ? null : game.getCurrentTurn()
		);

		sendToPlayers(update);
	}

	private void sendToPlayers(GameMessage message) {

		sendMessage(player1, message);
		sendMessage(player2, message);
	}

	private void sendMessage(ConnectionToClient client,
							 GameMessage message) {

		if (client == null) {
			return;
		}

		try {
			client.sendToClient(message);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void sendError(ConnectionToClient client,
						   String text) {

		GameMessage error = new GameMessage("ERROR");
		error.setText(text);

		sendMessage(client, error);
	}

	private void removePlayer(ConnectionToClient client) {

		if (client != player1 && client != player2) {
			return;
		}

		ConnectionToClient remaining =
				client == player1 ? player2 : player1;

		player1 = remaining;
		player2 = null;

		game = null;
		player1Symbol = null;
		player2Symbol = null;

		if (remaining != null) {

			GameMessage message = new GameMessage("DISCONNECT");
			message.setText(
					"The other player disconnected. Waiting for a new player..."
			);

			sendMessage(remaining, message);
		}
	}
	@Override
	protected synchronized void clientDisconnected(
			ConnectionToClient client) {

		removePlayer(client);
	}
	@Override
	protected synchronized void clientException(
			ConnectionToClient client, Throwable exception) {

		removePlayer(client);
	}
}