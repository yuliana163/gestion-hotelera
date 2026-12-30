import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { Habitacion } from './habitacion';

describe('Habitacion', () => {
  it('consulta la API de habitaciones', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    const servicio = TestBed.inject(Habitacion);
    const http = TestBed.inject(HttpTestingController);
    servicio.getHabitaciones().subscribe(datos => expect(datos).toEqual([]));
    http.expectOne('http://localhost:8080/habitaciones').flush([]);
    http.verify();
  });
});
