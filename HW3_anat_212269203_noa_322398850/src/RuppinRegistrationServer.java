import java.io.*;
import java.net.*;
import java.util.*;
public class RuppinRegistrationServer {

	public static void main(String[] args) {
		List<Client> clientState=new ArrayList<Client>();
		ServerSocket serverSocket=null;
		try {
			serverSocket=new ServerSocket(4445);
			while(true)
			{
				Socket clientSocket=null;
				try {
					clientSocket=serverSocket.accept();
					ClientHendler ch=new ClientHendler(clientSocket,2,clientState);
					ch.start();
				}catch(IOException e) {
					System.err.println("accept failed."+e.getMessage());
					continue;
				}
			}
		}
		catch(IOException e) {
			 System.err.println("Could not listen on port: 4445.");
	            System.exit(1);
		}
		finally {
		    if (serverSocket != null && !serverSocket.isClosed()) {
		        try {
		            serverSocket.close();
		            System.out.println("Server socket closed.");
		        } catch (IOException e) {
		            System.err.println("Error closing server socket: " + e.getMessage());
		        }
		    }
		}	
	}
}
