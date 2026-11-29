import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Client, ClientService } from './client.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private service = inject(ClientService);

  clients = signal<Client[]>([]);
  erreur = signal('');
  nouveau: Client = { nom: '', prenom: '', email: '' };

  ngOnInit() { this.charger(); }

  charger() {
    this.service.getAll().subscribe({
      next: data => { this.clients.set(data); this.erreur.set(''); },
      error: () => this.erreur.set('Backend injoignable')
    });
  }

  ajouter() {
    this.service.add(this.nouveau).subscribe(() => {
      this.nouveau = { nom: '', prenom: '', email: '' };
      this.charger();
    });
  }

  supprimer(id?: number) {
    if (id) this.service.delete(id).subscribe(() => this.charger());
  }
}