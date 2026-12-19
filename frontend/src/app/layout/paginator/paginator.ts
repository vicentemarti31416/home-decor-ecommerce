import { CommonModule } from '@angular/common';
import { Component, signal } from '@angular/core';
import { Pageable } from '../../shared/models/Pageable';

@Component({
  selector: 'app-paginator',
  imports: [
    CommonModule
  ],
  templateUrl: './paginator.html',
  styleUrl: './paginator.css',
})
export class Paginator {

  numberOfPage = signal<number | null>(0);
  totalPages = signal<number | null>(null);
  range = signal<number[]>([]);
  totalElements = signal<number | null>(null);
  pageable = signal<Pageable>({ page: 0, size: 5 });
  calculatedPage = signal<number | null>(0);
  showHint = signal<boolean>(true);
  
  min: number;
  max: number;


  findItems(page: number) {
    this.pageable.set({ ...this.pageable(), page: page });
    this.calculatedPage.set(this.calculateLimits(page));
  }

  /** 
   * Setea en el signal numberOfPage el número de página actual de las reseñas
   * Math.max devuelve el valor máximo, y Math.min el mínimo, es decir, en caso de que se indique un número menor que 0
   * o mayor que el número máximo de páginas siempre devolverá un número entre o y el número máximo de páginas
   * para no pedir una página que no existe
   */
  calculateLimits(page: number): number {
    page = Math.max(0, Math.min(page, this.totalPages() - 1));
    this.numberOfPage.set(page);
    return page;
  }

  /**
   * Calcula los rangos del número de elementos mostrados en la tabla donde dice "Mostrando... elementos de..."
   * Ej: Si hay 10 elementos, estamos en la primera página y se muestran 5 elementos por página mostrará
   * "Mostrando 1-5 elementos de 10" (min, max, totalElements)
   */
  calculateElementsRange() {
    this.min = this.totalElements() === 0 ? 0 : this.numberOfPage() * 5 + 1;
    (this.numberOfPage() + 1) * 5 > this.totalElements()
      ? (this.max = this.totalElements())
      : (this.max = (this.numberOfPage() + 1) * 5);
  }

  /**
   * Calcula los números que se mostrarán en los botones del paginador para mostrar los números de página 
   * El primer if es por si hay menos páginas que 5, que es el máximo de botones que se mostrarán.
   * Evita que se muestren botones de páginas que no existen
   * El primer else if es para cuando se han seleccionado las primeras páginas
   * El segundo else if es para cuando se ha seleccionado una de las últimas páginas
   * El último, el else, es para cuando se haya elegido una página intermedia
   */
  calculatePageRange() {
    if (this.totalPages() <= 5) {
      this.range.set(Array.from({ length: this.totalPages() }, (_, i) => i + 1));
    } else if (
      this.numberOfPage() == 0
      || this.numberOfPage() == 1
      || this.numberOfPage() == 2) {
      this.range.set(Array.from({ length: 5 }, (_, i) => i + 1));
    } else if (
      this.numberOfPage() == this.totalPages() - 1
      || this.numberOfPage() == this.totalPages() - 2
      || this.numberOfPage() == this.totalPages() - 3
    ) {
      this.range.set([
        this.totalPages() - 4,
        this.totalPages() - 3,
        this.totalPages() - 2,
        this.totalPages() - 1,
        this.totalPages(),
      ]);
    } else {
      this.range.set([
        this.numberOfPage() - 1,
        this.numberOfPage(),
        this.numberOfPage() + 1,
        this.numberOfPage() + 2,
        this.numberOfPage() + 3,
      ]);
    }
  }

}






