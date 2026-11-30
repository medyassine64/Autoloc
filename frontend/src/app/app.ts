import { Component, OnInit, computed, inject, signal } from '@angular/core';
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
  recherche = signal('');
  chargement = signal(false);
  message = signal<{ type: 'succes' | 'erreur'; texte: string } | null>(null);
  nouveau: Client = { nom: '', prenom: '', email: '' };

  clientsFiltres = computed(() => {
    const q = this.recherche().toLowerCase().trim();
    return this.clients().filter(c =>
      !q || `${c.nom} ${c.prenom} ${c.email}`.toLowerCase().includes(q)
    );
  });

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.chargement.set(true);
    this.service.getAll().subscribe({
      next: data => {
        this.clients.set(data);
        this.chargement.set(false);
      },
      error: () => {
        this.chargement.set(false);
        this.afficher('erreur', 'Impossible de joindre le backend (http://localhost:8089).');
      }
    });
  }

  ajouter() {
    if (!this.nouveau.nom.trim() || !this.nouveau.email.trim()) {
      this.afficher('erreur', "Le nom et l'email sont obligatoires.");
      return;
    }
    this.service.add(this.nouveau).subscribe({
      next: () => {
        this.afficher('succes', 'Client ajouté avec succès.');
        this.nouveau = { nom: '', prenom: '', email: '' };
        this.charger();
      },
      error: () => this.afficher('erreur', "Erreur lors de l'ajout du client.")
    });
  }

  supprimer(c: Client) {
    if (!c.id || !confirm(`Supprimer ${c.prenom} ${c.nom} ?`)) return;
    this.service.delete(c.id).subscribe({
      next: () => {
        this.afficher('succes', 'Client supprimé.');
        this.charger();
      },
      error: () => this.afficher('erreur', 'Erreur lors de la suppression.')
    });
  }

  initiales(c: Client): string {
    return ((c.prenom || '').charAt(0) + (c.nom || '').charAt(0)).toUpperCase() || '?';
  }

  private afficher(type: 'succes' | 'erreur', texte: string) {
    this.message.set({ type, texte });
    setTimeout(() => this.message.set(null), 3000);
  }
}