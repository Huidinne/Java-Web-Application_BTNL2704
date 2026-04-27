package org.example.btnl_2704.repository;

import org.example.btnl_2704.model.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {
}

