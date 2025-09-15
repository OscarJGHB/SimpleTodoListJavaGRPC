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
    public static void main(String[] args) throws Exception {
        String user = "world";
        // Access a service running on the local machine on port 50051
        String target = "localhost:8000";
        ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create())
                .build();
        try {
            TodoClient client = new TodoClient(channel);
            Todo.TodoItem tdr = Todo.TodoItem.newBuilder().setTitle("Hello World").setStatus(Todo.TodoStatus.COMPLETED).build();
            Todo.TodoResponse response = client.blockingStub.addTodo(tdr);
        } finally {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
