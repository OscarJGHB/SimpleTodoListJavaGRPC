import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import protos.Todo;
import protos.TodoManagerGrpc;
import com.google.protobuf.Descriptors.FieldDescriptor;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class TodoServer {
    private static final Logger logger = Logger.getLogger(TodoServer.class.getName());
    private Server server;
    private void start() throws IOException {
        int port = 8000;

        ExecutorService executor = Executors.newFixedThreadPool(2);
        server = Grpc.newServerBuilderForPort(port, InsecureServerCredentials.create())
                .executor(executor)
                .addService(new TodoImpl())
                .build()
                .start();
        logger.info("Server started, listening on " + port);

        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                // Use stderr here since the logger may have been reset by its JVM shutdown hook.
                System.err.println("*** shutting down gRPC server since JVM is shutting down");
                try {
                    TodoServer.this.stop();
                } catch (InterruptedException e) {
                    if (server != null) {
                        server.shutdownNow();
                    }
                    e.printStackTrace(System.err);
                } finally {
                    executor.shutdown();
                }
                System.err.println("*** server shut down");
            }
        });
    }
    private void stop() throws InterruptedException {
        if (server != null) {
            server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
        }
    }
    private void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        final TodoServer server = new TodoServer();
        server.start();
        server.blockUntilShutdown();
    }

    private class TodoImpl extends TodoManagerGrpc.TodoManagerImplBase{

        private Todo.TodoList todoList = Todo.TodoList.newBuilder().build();

        @Override
        public void addTodo(Todo.TodoItem request, StreamObserver<Todo.TodoResponse> responseObserver) {
            // TODO:
            // 1) if an item already exists with the request's title or the request's
            //    status is protos::TodoStatus::COMPLETED, then set the response's
            //    success = false
            // 2) otherwise add the item this server's map of Todos and set the
            //    response's success = true
            List<Todo.TodoItem> todoItems = todoList.getItemsList();
            for(Todo.TodoItem item : todoItems) {
                System.out.println("HELLO");
            }
            responseObserver.onNext(returnTodoResponse(true));
            responseObserver.onCompleted();
        }

        @Override
        public void getTodos(Todo.Empty request, StreamObserver<Todo.TodoList> responseObserver) {
            responseObserver.onNext(getTodoList());
            responseObserver.onCompleted();
        }

        @Override
        public void editTodo(Todo.TodoItem request, StreamObserver<Todo.TodoResponse> responseObserver) {
            responseObserver.onNext(returnTodoResponse(true));
            responseObserver.onCompleted();
        }

        private Todo.TodoList getTodoList() {
            return todoList;
        }

        private Todo.Empty returnEmpty() {
            return Todo.Empty.newBuilder().build();
        }

        private Todo.TodoResponse returnTodoResponse(boolean bool) {
            Todo.TodoResponse.Builder responseBuilder = Todo.TodoResponse.newBuilder();
            responseBuilder.setSuccess(bool);
            return responseBuilder.build();
        }
    }


}


