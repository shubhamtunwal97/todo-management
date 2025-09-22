import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TodoItemComponent } from './todo-item.component';
import { Todo } from '../../models/todo.model';

describe('TodoItemComponent', () => {
  let component: TodoItemComponent;
  let fixture: ComponentFixture<TodoItemComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ TodoItemComponent ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TodoItemComponent);
    component = fixture.componentInstance;
    component.todo = { id: '1', description: 'Test todo', completionDate: '01.01.2024' };
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should emit delete event when onDelete is called', () => {
    spyOn(component.delete, 'emit');

    component.onDelete();

    expect(component.delete.emit).toHaveBeenCalledWith('1');
  });

  it('should format display date correctly', () => {
    const formattedDate = component.formatDisplayDate('15.03.2024');
    expect(formattedDate).toBe('15 Mar 2024');
  });

  it('should detect overdue todos', () => {
    const yesterday = new Date();
    yesterday.setDate(yesterday.getDate() - 1);
    const day = yesterday.getDate().toString().padStart(2, '0');
    const month = (yesterday.getMonth() + 1).toString().padStart(2, '0');
    const year = yesterday.getFullYear();

    component.todo.completionDate = `${day}.${month}.${year}`;

    expect(component.isOverdue()).toBe(true);
  });

  it('should detect todos due today', () => {
    const today = new Date();
    const day = today.getDate().toString().padStart(2, '0');
    const month = (today.getMonth() + 1).toString().padStart(2, '0');
    const year = today.getFullYear();

    component.todo.completionDate = `${day}.${month}.${year}`;

    expect(component.isDueToday()).toBe(true);
  });

  it('should not be overdue for future dates', () => {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    const day = tomorrow.getDate().toString().padStart(2, '0');
    const month = (tomorrow.getMonth() + 1).toString().padStart(2, '0');
    const year = tomorrow.getFullYear();

    component.todo.completionDate = `${day}.${month}.${year}`;

    expect(component.isOverdue()).toBe(false);
    expect(component.isDueToday()).toBe(false);
  });
});