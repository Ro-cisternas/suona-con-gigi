import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { FriendService } from 'src/app/core/services/friend.service';

@Component({
  selector: 'app-public-profile',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './public-profile.component.html',
  styleUrls: ['./public-profile.component.css']
})
export class PublicProfileComponent implements OnInit {
  username: string | null = null;
  friendProfile: any = null;

  constructor(
    private route: ActivatedRoute,
    private friendService: FriendService
  ) {} 

  ngOnInit(): void {
    this.username = this.route.snapshot.paramMap.get('username');
    if (this.username) {
      // Usiamo getPublicProfile e tipizziamo (res: any) per evitare errori
      this.friendService.getPublicProfile(this.username).subscribe({
        next: (res: any) => {
        console.log("Dati ricevuti:", res);
        // Se il tuo backend avvolge i dati in 'data', prendiamo quelli
        this.friendProfile = res.data ? res.data : res;
    },

        error: (err: any) => {
          console.error("Errore nel caricamento profilo", err);
        }
      });
    }
  }
}
