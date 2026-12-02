package com.example.HelloWorld.repository;


import com.example.HelloWorld.models.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {

}
