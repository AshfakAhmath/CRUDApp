package com.example.HelloWorld;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/todo")
public class TodoController {

    @Autowired
    private TodoService todoService;

    @GetMapping("/get")
    String getTodoService(){
        todoService.printTodo();
        return "Todo";
    }

    @GetMapping("/{id}")
    String getTodo(@PathVariable long id){
        return "Todo with " + id;
    }

    @GetMapping("")
    String getTodoId(@RequestParam("TodoId") long id){
        return "Todo with ? " + id;
    }

    @PostMapping("/create")
    String createAccount(@RequestBody String body){
        return body;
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
