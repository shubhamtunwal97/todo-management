import { Component, OnInit } from '@angular/core';
import { TodoService } from '../../services/todo.service';
import { Todo } from '../../models/todo.model';

@Component({
  selector: 'app-todo-list',
  templateUrl: './todo-list.component.html',
  styleUrls: ['./todo-list.component.scss']
})
export class TodoListComponent implements OnInit {
  todos: Todo[] = [];
  loading = false;
  error: string | null = null;
  newTodo: Todo = { description: '', completionDate: '' };

  constructor(private todoService: TodoService) {}

  ngOnInit(): void {
    this.loadTodos();
  }

  loadTodos(): void {
    this.loading = true;
    this.error = null;

    this.todoService.getAllTodos().subscribe({
      next: (todos) => {
        this.todos = todos;
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
        console.error('Error loading todos:', error);
      }
    });
  }

  createTodo(): void {
    if (!this.newTodo.description.trim() || !this.newTodo.completionDate.trim()) {
      this.error = 'Please provide both description and completion date';
      return;
    }

    this.loading = true;
    this.error = null;

    this.todoService.createTodo(this.newTodo).subscribe({
      next: (createdTodo) => {
        this.todos.push(createdTodo);
        this.newTodo = { description: '', completionDate: '' };
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
        console.error('Error creating todo:', error);
      }
    });
  }

  deleteTodo(id: string): void {
    if (!confirm('Are you sure you want to delete this TODO?')) {
      return;
    }

    this.loading = true;
    this.error = null;

    this.todoService.deleteTodo(id).subscribe({
      next: () => {
        this.todos = this.todos.filter(todo => todo.id !== id);
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
        console.error('Error deleting todo:', error);
      }
    });
  }

  formatDate(dateString: string): string {
    const parts = dateString.split('.');
    if (parts.length === 3) {
      return `${parts[2]}-${parts[1].padStart(2, '0')}-${parts[0].padStart(2, '0')}`;
    }
    return dateString;
  }

  onDateChange(event: any): void {
    const date = new Date(event.target.value);
    const day = date.getDate().toString().padStart(2, '0');
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const year = date.getFullYear();
    this.newTodo.completionDate = `${day}.${month}.${year}`;
  }

  trackByTodoId(index: number, todo: Todo): string {
    return todo.id || index.toString();
  }
}