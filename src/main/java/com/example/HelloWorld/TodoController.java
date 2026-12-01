package com.example.HelloWorld;

import com.example.HelloWorld.models.Todo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/todo")
public class TodoController {

    @Autowired
    private TodoService todoService;

    @GetMapping("/get")
    String getTodoService(){
        return "Todo";
    }

    @GetMapping("/{id}")
    ResponseEntity<Todo> getTodo(@PathVariable long id){
        return new ResponseEntity<>(todoService.getTodoById(id), HttpStatus.OK) ;
    }

    @GetMapping("")
    String getTodoId(@RequestParam("TodoId") long id){
        return "Todo with ? " + id;
    }

    @PostMapping("/create")
    ResponseEntity<Todo> createAccount(@RequestBody Todo todo){
        return new ResponseEntity<>(todoService.createTodo(todo), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    String putTodo(@PathVariable long id){
        return "Put : " + id;
    }

    @DeleteMapping("/{id}")
    String deleteTodo(@PathVariable long id){
        return "Delete : " + id;
    }
}
