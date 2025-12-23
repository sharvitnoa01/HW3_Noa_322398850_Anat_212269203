
public class Main {

	public static void main(String[] args) {
		try {
            Client client = new Client();
            client.toStart();
        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        }
	}
}
