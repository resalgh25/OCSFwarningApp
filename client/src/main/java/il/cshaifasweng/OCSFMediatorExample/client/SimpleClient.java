package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;

public class SimpleClient extends AbstractClient {

	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {

		if (msg instanceof GameMessage) {

			GameMessage message = (GameMessage) msg;

			EventBus.getDefault().post(
					new il.cshaifasweng.OCSFMediatorExample.client.GameEvent(message)
			);

		} else {
			System.out.println(msg);
		}
	}

	public static SimpleClient getClient() {

		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}

		return client;
	}

	public static SimpleClient getClient(String host, int port) {

		if (client == null || !client.isConnected()) {
			client = new SimpleClient(host, port);
		}

		return client;
	}
}