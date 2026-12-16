import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Participant } from '../../shared/models/Participant';

@Injectable({
  providedIn: 'root',
})
export class ParticipantService {

  participant = signal<Participant | null>(null);
  participants = signal<Participant[]>([]);

  constructor(private httpClient: HttpClient) { }

  private url: string = '/api';

  public getParticipants() {
    this.httpClient.get<Participant[]>(`${this.url}/participants`).subscribe(participants => {
      this.participants.set(participants);
    });
  }
}
