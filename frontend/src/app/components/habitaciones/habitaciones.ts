import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { Habitacion } from '../../services/habitacion';
import { Habitacion as HabitacionModelo } from '../../models/habitacion';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-habitaciones',
  styleUrl: './habitaciones.css',
  templateUrl: './habitaciones.html',
})
export class Habitaciones implements OnInit {
  private habitacionService = inject(Habitacion);
  habitaciones = signal<HabitacionModelo[]>([]);
  cargando = signal(true);
  error = signal(false);
  hotel = signal('');
  hoteles = computed(() => [...new Set(this.habitaciones().map(h => h.hotel.nombre))].sort());
  visibles = computed(() => this.habitaciones().filter(h => !this.hotel() || h.hotel.nombre === this.hotel()));

  ngOnInit(): void {
    this.cargarHabitaciones();
  }

  cargarHabitaciones(): void {
    this.cargando.set(true);
    this.error.set(false);
    this.habitacionService.getHabitaciones().subscribe({
      next: datos => {
        this.habitaciones.set(datos.filter(h => h.estado && h.hotel?.estado));
        this.cargando.set(false);
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      }
    });
  }
}
