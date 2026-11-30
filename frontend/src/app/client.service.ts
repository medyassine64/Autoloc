import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Client {
  id?: number;
  nom: string;
  prenom: string;
  email: string;
}

// Adresse du backend vue depuis le NAVIGATEUR
export const API_URL = 'http://localhost:8089/api/clients';

@Injectable({ providedIn: 'root' })
export class ClientService {
  private http = inject(HttpClient);

  getAll() { return this.http.get<Client[]>(API_URL); }
  add(client: Client) { return this.http.post<Client>(API_URL, client); }
  delete(id: number) { return this.http.delete<void>(`${API_URL}/${id}`); }
}