import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-activate',
  imports: [],
  templateUrl: './activate.html',
  styleUrl: './activate.css',
})
export class Activate implements OnInit {
  private route = inject(ActivatedRoute);
  private httpClient = inject(HttpClient);

  status = signal<'loading' | 'success' | 'error'>('loading');
  message = signal<string>('');

  ngOnInit(): void {
    const token = this.route.snapshot.queryParamMap.get('token');

    if (!token) {
      this.status.set('error');
      this.message.set('El enlace de activación no es válido.');
      return;
    }

    this.httpClient.get<{ message: string }>('/api/users/enable', { params: { token } }).subscribe((response) => {
      this.message.set(response.message);
      this.status.set('success');
    });
  }
}
