import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { TodoService } from '../../services/todo.service';
import { Todo } from '../../models/todo.model';

@Component({
  selector: 'app-todo-list',
  templateUrl: './todo-list.component.html',
  styleUrls: ['./todo-list.component.scss']
})
export class TodoListComponent implements OnInit {
  @ViewChild('dateInput') dateInput!: ElementRef<HTMLInputElement>;

  todos: Todo[] = [];
  loading = false;
  creating = false;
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

    this.error = null;
    this.creating = true;
    const todoToCreate = { ...this.newTodo };

    this.todoService.createTodo(todoToCreate).subscribe({
      next: (createdTodo) => {
        console.log('Todo created successfully:', createdTodo);
        console.log('Current todos before update:', this.todos.length);

        // Add the new todo to the list immediately
        this.todos = [...this.todos, createdTodo];

        console.log('Current todos after update:', this.todos.length);

        // Reset form
        this.newTodo = { description: '', completionDate: '' };

        // Reset the date input field
        if (this.dateInput) {
          this.dateInput.nativeElement.value = '';
        }

        this.creating = false;
      },
      error: (error) => {
        this.error = error.message;
        this.creating = false;
        console.error('Error creating todo:', error);
      }
    });
  }

  deleteTodo(id: string): void {
    if (!confirm('Are you sure you want to delete this TODO?')) {
      return;
    }

    this.error = null;

    // Optimistically remove from UI immediately
    const originalTodos = [...this.todos];
    this.todos = this.todos.filter(todo => todo.id !== id);

    this.todoService.deleteTodo(id).subscribe({
      next: () => {
        console.log('Todo deleted successfully:', id);
        // Todo already removed from UI, no need to update again
      },
      error: (error) => {
        // Restore the original list if deletion fails
        this.todos = originalTodos;
        this.error = error.message;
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