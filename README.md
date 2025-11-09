🤖 Project: Multiuser Chatbot (Networking & Object-Based)
A foundational project demonstrating a client-server architecture for a multi-user chat application. The core focus is on Java Networking, Object-Based programming concepts, and database persistence.

✨ Key Features
Multiuser Capability: Implements a TCP Socket Server using Java Networking to handle simultaneous connections from multiple chat clients.

Object-Based Design: Utilizes Object-Oriented Programming (OOP) concepts, modeling users and messages as distinct objects.

Concurrency: Employs Multi-Threading on the server side to manage communication streams for each connected client in real-time.

Database Persistence: Uses JDBC with the MySQL connector to store and retrieve data (e.g., user profiles or chat history).

Flexible UI: Can be deployed with either a JSF (Web) or Swing (Desktop) interface.

Component	          Technology	          Version
Core Language	      Java	                JDK 21
Database	          MySQL	                Standard
Server	            XAMPP (for MySQL)	    Database Hosting
Networking	        Java Sockets (TCP)	  Server/Client Communication
UI	                JSF / Swing	          Interface Layer
Connector	          mysql-connector-java  JDBC Driver
                   -8.0.33.jar	

⚙️ Installation and Setup
Install Java: Ensure JDK 21 is installed and configured (check via java -version in the terminal).

Start Database: Run XAMPP and ensure the MySQL service is active.

Connector Setup: Download the mysql-connector-java-8.0.33.jar and add it to the project's library/classpath in your Java IDE (e.g., NetBeans, Eclipse).

Database: Create the necessary tables (e.g., users, chat_history) in your MySQL database.

Run:

Server: Run the main Java Server class first.

Client: Run multiple instances of the Client application to establish a multi-user environment.
