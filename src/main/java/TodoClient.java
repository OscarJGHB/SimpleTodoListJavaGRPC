import io.grpc.*;
import protos.Todo;
import protos.TodoManagerGrpc;

import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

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



    public static void main(String[] args) throws Exception {
        String user = "world";
        // Access a service running on the local machine on port 50051
        String target = "localhost:8000";
        ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create())
                .build();
        try {
            TodoClient client = new TodoClient(channel);
            client.blockingStub.addTodo(getTodoItem("Item1","1"));
            client.blockingStub.addTodo(getTodoItem("Item2","2"));
            client.blockingStub.addTodo(getTodoItem("Item3","1"));
            client.blockingStub.addTodo(getTodoItem("Item4","1"));
            client.blockingStub.editTodo(getTodoItem("Item1","2"));
            client.printTodos();
        } finally {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
