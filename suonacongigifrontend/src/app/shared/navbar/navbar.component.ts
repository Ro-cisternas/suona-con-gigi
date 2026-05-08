import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService }  from '../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent {
  auth = inject(AuthService);

  isOnline(lastSeen: string | undefined): boolean {
    // Se è l'utente corrente ed è loggato, mostralo online
    if (this.auth.isLoggedIn()) {
      return true; 
    }

    if (!lastSeen) return false;

    const last = new Date(lastSeen).getTime();
    const now = new Date().getTime();

    // Online se l'attività è avvenuta negli ultimi 5 minuti
    return (now - last) < (5 * 60 * 1000); 
  }
}