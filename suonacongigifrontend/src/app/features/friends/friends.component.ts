import { Component, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Friend } from "src/app/core/models/friend.model";
import { FriendService } from "src/app/core/services/friend.service";
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
@Component({
  selector: 'app-friends',
  templateUrl: './friends.component.html',
  styleUrls: ['./friends.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule]
})
export class FriendsComponent implements OnInit {
  friends: Friend[] = [];
  pendingRequests: Friend[] = [];
  targetUsername: string = '';
  isExpanded: boolean = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;
  private messageTimeout: any;

  constructor(private friendService: FriendService, private router: Router) {}

  ngOnInit(): void {
    this.refreshData();
  }

  // Ottimizzazione: un solo metodo per ricaricare tutto
private refreshData() {
  forkJoin({
    friends: this.friendService.getFriends(),
    pending: this.friendService.getPendingRequests()
  }).subscribe(({ friends, pending }) => {
    this.friends = friends;
    this.pendingRequests = pending;
  });
}

  // Funzione helper per gestire i feedback temporanei
  private showFeedback(message: string, isError: boolean = false) {
    if (this.messageTimeout) clearTimeout(this.messageTimeout);
    
    if (isError) {
      this.errorMessage = message;
      this.successMessage = null;
    } else {
      this.successMessage = message;
      this.errorMessage = null;
    }

    this.messageTimeout = setTimeout(() => {
      this.successMessage = null;
      this.errorMessage = null;
    }, 3000);
  }

  goToProfile(username: string) {
    this.router.navigate(['/profilo', username]); 
  }

  onSendRequest() {
    const name = this.targetUsername?.trim();
    if (!name) return;

    this.friendService.sendRequest(name).subscribe({
      next: (res) => {
        this.showFeedback(res);
        this.targetUsername = '';
      },
      error: (err) => this.showFeedback(err.error || "Impossibile inviare la richiesta", true)
    });
  }

  onAccept(requestId: number) {
    this.friendService.acceptRequest(requestId).subscribe({
      next: () => {
        this.refreshData();
        this.showFeedback("Richiesta accettata! 🎸");
      },
      error: () => this.showFeedback("Errore durante l'accettazione", true)
    });
  }

onReject(requestId: number) {
  this.friendService.rejectRequest(requestId).subscribe({
    next: () => {
      this.refreshData(); // 👈 ricarichi tutto in modo coerente
      this.showFeedback("Richiesta rifiutata");
    },
    error: () => this.showFeedback("Errore durante il rifiuto", true)
  });
}

  toggleCrew() {
    this.isExpanded = !this.isExpanded;
  }
}