import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TodoService } from './todo.service';
import { Todo } from '../models/todo.model';

describe('TodoService', () => {
  let service: TodoService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [TodoService]
    });
    service = TestBed.inject(TodoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should retrieve all todos', () => {
    const mockTodos: Todo[] = [
      { id: '1', description: 'Test todo 1', completionDate: '01.01.2024' },
      { id: '2', description: 'Test todo 2', completionDate: '02.02.2024' }
    ];

    service.getAllTodos().subscribe(todos => {
      expect(todos.length).toBe(2);
      expect(todos).toEqual(mockTodos);
    });

    const req = httpMock.expectOne('http://localhost:8080/api/todos');
    expect(req.request.method).toBe('GET');
    req.flush(mockTodos);
  });

  it('should create a todo', () => {
    const newTodo: Todo = { description: 'New todo', completionDate: '03.03.2024' };
    const createdTodo: Todo = { id: '3', description: 'New todo', completionDate: '03.03.2024' };

    service.createTodo(newTodo).subscribe(todo => {
      expect(todo).toEqual(createdTodo);
    });

    const req = httpMock.expectOne('http://localhost:8080/api/todos');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newTodo);
    req.flush(createdTodo);
  });

  it('should delete a todo', () => {
    const todoId = '1';

    service.deleteTodo(todoId).subscribe(response => {
      expect(response).toBeUndefined();
    });

    const req = httpMock.expectOne(`http://localhost:8080/api/todos/${todoId}`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should handle error responses', () => {
    service.getAllTodos().subscribe({
      next: () => fail('Should have failed'),
      error: (error) => {
        expect(error.message).toContain('Server Error');
      }
    });

    const req = httpMock.expectOne('http://localhost:8080/api/todos');
    req.flush('Error', { status: 500, statusText: 'Internal Server Error' });
  });
});