import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { Habitaciones } from './habitaciones';
import { Habitacion } from '../../services/habitacion';

describe('Habitaciones', () => {
  it('muestra las habitaciones activas del catálogo', async () => {
    await TestBed.configureTestingModule({
      imports: [Habitaciones],
      providers: [{
        provide: Habitacion,
        useValue: { getHabitaciones: () => of([{
          id: 1, numero: 101, tipo: 'Doble', capacidadMaxima: 2, precioPorNoche: 95,
          descripcion: 'Habitación de ejemplo', estado: true,
          hotel: { id: 1, nombre: 'Hotel Mirador', ubicacion: 'Palma', categoria: 4, estado: true }
        }]) }
      }]
    }).compileComponents();
    const fixture = TestBed.createComponent(Habitaciones);
    fixture.detectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Hotel Mirador');
    expect(fixture.nativeElement.textContent).toContain('Doble');
  });
});
