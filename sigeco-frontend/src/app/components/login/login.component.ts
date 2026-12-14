import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html'
})
export class LoginComponent {

  usuario = '';
  password = '';
  error = '';

  constructor(private authService: AuthService, private router: Router) { }

  entrar() {
    this.error = '';
    this.authService.login(this.usuario, this.password)
      .then(() => this.router.navigate(['/pedidos']))
      .catch(() => this.error = 'Usuario o contraseña incorrectos');
  }
}
