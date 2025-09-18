import io.grpc.*;
import protos.Todo;
import protos.TodoManagerGrpc;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.io.*;

public class TodoClient {

    private static final Logger logger = Logger.getLogger(TodoClient.class.getName());

    private final TodoManagerGrpc.TodoManagerBlockingStub blockingStub;

    public TodoClient(Channel channel) {
        this.blockingStub =  TodoManagerGrpc.newBlockingStub(channel);
    }

    public static Todo.TodoItem getTodoItem(String title, String status){
        Todo.TodoStatus todoStatus;
        switch(status.trim().toUpperCase()) {
            case "2","COMPLETED":
                todoStatus = Todo.TodoStatus.COMPLETED;
                break;
            case "1","IN_PROGRESS":
                todoStatus = Todo.TodoStatus.IN_PROGRESS;
                break;
            case "0","NOT_STARTED":
                todoStatus = Todo.TodoStatus.NOT_STARTED;
                break;
            default:
                throw new IllegalArgumentException("Invalid status");
        }

        return Todo.TodoItem.newBuilder().setTitle(title).setStatus(todoStatus).build();
    }

    public void printTodos(){
        Todo.Empty emptyRequest = Todo.Empty.newBuilder().build();
        Todo.TodoList tdl = this.blockingStub.getTodos(emptyRequest);
        for(int i = 0; i < tdl.getItemsCount(); i++){
            Todo.TodoItem item = tdl.getItems(i);
            System.out.printf("Item %d: %s with status: %s\n",i,item.getTitle(),item.getStatus());
        }
    }

    public static String fileToString(File fileName) throws IOException {
        FileInputStream fis = new FileInputStream(fileName);
        String content = new String(fis.readAllBytes());
        fis.close();
        return content;
    }

    public static void callTodoGRPC(String stringToParse, TodoClient client){
        String[] grpcCall = stringToParse.split("\n");
        Todo.TodoResponse response = Todo.TodoResponse.newBuilder().build();
        for(String callStr : grpcCall){
            String[] callArr = callStr.split("\\s+");
            try{
                switch (callArr[0].trim().toUpperCase()) {
                    case "ADD":
                        response = client.blockingStub.addTodo(getTodoItem(callArr[1],callArr[2]));
                        break;
                    case "EDIT":
                        response = client.blockingStub.editTodo(getTodoItem(callArr[1],callArr[2]));
                        break;
                }
                if(!response.getSuccess())
                {
                    System.out.println("Action failed for item: " +callArr[1]);
                }
            }
            catch(NullPointerException ex){
                throw new IllegalArgumentException("Missing a few parameters: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String target = "localhost:8000";
        ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create())
                .build();

        TodoClient client = new TodoClient(channel);

        if(args.length == 1){
            File todoFile = new File(args[0]);
            if(!todoFile.exists() || todoFile.isDirectory()){
                throw new IllegalArgumentException("File does not exist is a directory");
            }
            callTodoGRPC(fileToString(todoFile), client);
            client.printTodos();
        }
        else{
            try {
                client.blockingStub.addTodo(getTodoItem("Item1","1"));
                client.blockingStub.addTodo(getTodoItem("Item2","2"));
                client.blockingStub.addTodo(getTodoItem("Item3","1"));
                client.blockingStub.addTodo(getTodoItem("Item4","1"));
                client.printTodos();
            }
            catch(Exception ex){
                System.out.println(ex.getMessage());
            }
        }

        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
    }
}
