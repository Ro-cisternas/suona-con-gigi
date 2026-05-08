import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Friend } from '../models/friend.model';

@Injectable({
  providedIn: 'root'
})
export class FriendService {
  private apiUrl = 'http://localhost:8080/suonacongigi/api/friends';

  constructor(private http: HttpClient) { }

  // Gestione Richieste
  sendRequest(username: string): Observable<string> {
    return this.http.post(`${this.apiUrl}/request/${username}`, {}, { responseType: 'text' });
  }

  acceptRequest(requestId: number): Observable<string> {
    return this.http.put(`${this.apiUrl}/accept/${requestId}`, {}, { responseType: 'text' });
  }

  rejectRequest(requestId: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/reject/${requestId}`, { responseType: 'text' });
  }

  // Caricamento Dati
  getFriends(): Observable<Friend[]> {
    return this.http.get<Friend[]>(`${this.apiUrl}/list`);
  }

  getPendingRequests(): Observable<Friend[]> {
    return this.http.get<Friend[]>(`${this.apiUrl}/requests/received`);
  }

  getPublicProfile(username: string): Observable<any> {
    // Ottimizzato: usa la variabile apiUrl invece dell'URL cablato
    return this.http.get<any>(`${this.apiUrl}/search?username=${username}`);
  }
}
