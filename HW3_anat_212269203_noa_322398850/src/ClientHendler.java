import java.io.*;
import java.net.*;
import java.util.*;
public class ClientHendler extends Thread{
	Socket clientSocket=null;
	int choiceP;
	List<Client>clientState;
	private static int counter = 1;
    private int connectionNum; 

	public ClientHendler(Socket c,int choiceP,List<Client>clientState) {
		clientSocket=c;
		this.choiceP=choiceP;
		this.clientState=clientState;
		connectionNum=counter++;
	}
	public ClientHendler(Socket c,int choiceP) {
		clientSocket=c;
		this.choiceP=choiceP;
		this.clientState=null;
	}
	@Override public void run()
	{	
		Thread.currentThread().setName(String.valueOf(connectionNum));
		try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true); BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())))
		{
			String inputLine, outputLine;
			if(choiceP==1) {
				KnockKnockProtocol kkp = new KnockKnockProtocol();
		        outputLine = kkp.processInput(null);
		        out.println(outputLine);
		        while ((inputLine = in.readLine()) != null) {
		    		if (inputLine.equals("q"))  break;
		                 outputLine = kkp.processInput(inputLine);
		                 out.println(outputLine);
				}
			}
			else{
			    Queue<String> messages = new LinkedList<>();
			    RuppinRegistrationProtocol rrp =new RuppinRegistrationProtocol(clientState);
			    messages = rrp.processInput(null);
			    while (!messages.isEmpty()) {
			        out.println(messages.poll());
			    }

			    while ((inputLine = in.readLine()) != null) {
			    	System.out.println("Client"+Thread.currentThread().getName()+" : "+inputLine);

			        if (inputLine.equals("q"))
			            break;

			        messages = rrp.processInput(inputLine);

			        while (!messages.isEmpty()) {
			            out.println(messages.poll());
			        }
			    }
			}

		}catch (IOException e) {
		    System.err.println("ERROR"+e.getMessage());
	}   
	}
}
		
		
		
		
	
