import { Component, Input, Output, EventEmitter } from '@angular/core';
import { Todo } from '../../models/todo.model';

@Component({
  selector: 'app-todo-item',
  templateUrl: './todo-item.component.html',
  styleUrls: ['./todo-item.component.scss']
})
export class TodoItemComponent {
  @Input() todo!: Todo;
  @Output() delete = new EventEmitter<string>();

  onDelete(): void {
    if (this.todo.id) {
      this.delete.emit(this.todo.id);
    }
  }

  formatDisplayDate(dateString: string): string {
    const parts = dateString.split('.');
    if (parts.length === 3) {
      const months = [
        'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
        'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'
      ];
      const day = parseInt(parts[0]);
      const month = parseInt(parts[1]) - 1;
      const year = parseInt(parts[2]);

      if (month >= 0 && month < 12) {
        return `${day} ${months[month]} ${year}`;
      }
    }
    return dateString;
  }

  isOverdue(): boolean {
    const parts = this.todo.completionDate.split('.');
    if (parts.length === 3) {
      const day = parseInt(parts[0]);
      const month = parseInt(parts[1]) - 1;
      const year = parseInt(parts[2]);
      const todoDate = new Date(year, month, day);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      return todoDate < today;
    }
    return false;
  }

  isDueToday(): boolean {
    const parts = this.todo.completionDate.split('.');
    if (parts.length === 3) {
      const day = parseInt(parts[0]);
      const month = parseInt(parts[1]) - 1;
      const year = parseInt(parts[2]);
      const todoDate = new Date(year, month, day);
      const today = new Date();
      return todoDate.toDateString() === today.toDateString();
    }
    return false;
  }
}