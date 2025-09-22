import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';

import { TodoListComponent } from './todo-list.component';
import { TodoItemComponent } from '../todo-item/todo-item.component';
import { TodoService } from '../../services/todo.service';
import { Todo } from '../../models/todo.model';

describe('TodoListComponent', () => {
  let component: TodoListComponent;
  let fixture: ComponentFixture<TodoListComponent>;
  let mockTodoService: jasmine.SpyObj<TodoService>;

  beforeEach(async () => {
    const spy = jasmine.createSpyObj('TodoService', ['getAllTodos', 'createTodo', 'deleteTodo']);

    await TestBed.configureTestingModule({
      declarations: [ TodoListComponent, TodoItemComponent ],
      imports: [ FormsModule ],
      providers: [
        { provide: TodoService, useValue: spy }
      ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TodoListComponent);
    component = fixture.componentInstance;
    mockTodoService = TestBed.inject(TodoService) as jasmine.SpyObj<TodoService>;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load todos on init', () => {
    const mockTodos: Todo[] = [
      { id: '1', description: 'Test todo 1', completionDate: '01.01.2024' },
      { id: '2', description: 'Test todo 2', completionDate: '02.02.2024' }
    ];
    mockTodoService.getAllTodos.and.returnValue(of(mockTodos));

    component.ngOnInit();

    expect(component.todos).toEqual(mockTodos);
    expect(component.loading).toBe(false);
    expect(mockTodoService.getAllTodos).toHaveBeenCalled();
  });

  it('should handle error when loading todos', () => {
    const errorMessage = 'Failed to load todos';
    mockTodoService.getAllTodos.and.returnValue(throwError(() => new Error(errorMessage)));

    component.ngOnInit();

    expect(component.error).toBe(errorMessage);
    expect(component.loading).toBe(false);
  });

  it('should create a new todo', () => {
    const newTodo: Todo = { description: 'New todo', completionDate: '03.03.2024' };
    const createdTodo: Todo = { id: '3', ...newTodo };

    component.newTodo = newTodo;
    mockTodoService.createTodo.and.returnValue(of(createdTodo));

    component.createTodo();

    expect(component.todos).toContain(createdTodo);
    expect(component.newTodo.description).toBe('');
    expect(component.newTodo.completionDate).toBe('');
    expect(mockTodoService.createTodo).toHaveBeenCalledWith(newTodo);
  });

  it('should show error when creating todo with empty description', () => {
    component.newTodo = { description: '', completionDate: '03.03.2024' };

    component.createTodo();

    expect(component.error).toBe('Please provide both description and completion date');
    expect(mockTodoService.createTodo).not.toHaveBeenCalled();
  });

  it('should delete a todo', () => {
    const todoId = '1';
    const initialTodos: Todo[] = [
      { id: '1', description: 'Test todo 1', completionDate: '01.01.2024' },
      { id: '2', description: 'Test todo 2', completionDate: '02.02.2024' }
    ];
    component.todos = [...initialTodos];
    mockTodoService.deleteTodo.and.returnValue(of(undefined));
    spyOn(window, 'confirm').and.returnValue(true);

    component.deleteTodo(todoId);

    expect(component.todos.length).toBe(1);
    expect(component.todos.find(todo => todo.id === todoId)).toBeUndefined();
    expect(mockTodoService.deleteTodo).toHaveBeenCalledWith(todoId);
  });

  it('should not delete todo when user cancels confirmation', () => {
    const todoId = '1';
    const initialTodos: Todo[] = [
      { id: '1', description: 'Test todo 1', completionDate: '01.01.2024' },
      { id: '2', description: 'Test todo 2', completionDate: '02.02.2024' }
    ];
    component.todos = [...initialTodos];
    spyOn(window, 'confirm').and.returnValue(false);

    component.deleteTodo(todoId);

    expect(component.todos.length).toBe(2);
    expect(mockTodoService.deleteTodo).not.toHaveBeenCalled();
  });

  it('should format date correctly', () => {
    const formattedDate = component.formatDate('15.03.2024');
    expect(formattedDate).toBe('2024-03-15');
  });

  it('should convert date change event to DD.MM.YYYY format', () => {
    const mockEvent = {
      target: { value: '2024-03-15' }
    };

    component.onDateChange(mockEvent);

    expect(component.newTodo.completionDate).toBe('15.03.2024');
  });

  it('should track todos by id', () => {
    const todo: Todo = { id: '1', description: 'Test', completionDate: '01.01.2024' };

    const result = component.trackByTodoId(0, todo);

    expect(result).toBe('1');
  });
});