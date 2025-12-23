import java.io.*;
import java.net.*;
public class KnockKnockServer {

	public static void main(String[] args) {
		ServerSocket serverSocket=null;
		try {
            serverSocket = new ServerSocket(4444);
            while(true)
    		{
    	        Socket clientSocket = null;
    	        try {
    	            clientSocket = serverSocket.accept();
    	            ClientHendler ch=new ClientHendler(clientSocket,1);
    	            ch.start();
    	        } catch (IOException e) {
    	            System.err.println("Accept failed."+e.getMessage());
    	            continue;
    	        }
    	    }
        } 
	    catch (IOException e) 
	    {
            System.err.println("Could not listen on port: 4444.");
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
