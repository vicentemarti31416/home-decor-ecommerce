import { Component, computed, effect, inject, signal, viewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient, HttpParams } from '@angular/common/http';
import { RatingResponse } from '../../shared/models/RatingResponse';
import { CurrencyPipe, DecimalPipe, NgClass } from '@angular/common';
import { ProductStateService } from '../../core/services/product-state-service';
import { Chat } from '../../layout/chat/chat';
import { Page } from '../../shared/models/Page';
import { Paginator } from '../../layout/paginator/paginator';

@Component({
  selector: 'app-reviews',
  imports: [
    CurrencyPipe,
    DecimalPipe,
    NgClass,
    Chat,
    Paginator
  ],
  templateUrl: './reviews.html',
  styleUrl: './reviews.css',
})
export class Reviews {

  productState = inject(ProductStateService);
  route = inject(ActivatedRoute);
  router = inject(Router);
  httpClient = inject(HttpClient);

  product = this.productState.product;

  paginator = viewChild(Paginator);

  ratingResponses = signal<RatingResponse[]>([]);
  selectedStars = signal<number | null>(null);

  constructor() {
    effect(() => {
      this.paginator()?.pageable()?.page;
      this.getReviews();
    })
  }

  /**
   * Se usa computed porque stars deriva de ratings, no es un estado propio
   * La doble interrogación es el nullish coalescing operator (operador de fusión nula)
   * si this.product()?.rating no es null o undefined usa ese valor, sino, usa 0
   * Evita que dé errores al pintar las estrellas si el producto no tiene rating
   * En caso de no tenerlo el valor será 0 y todas las estrellas irán vacías
   * El computed sirve para dibujar cada estrella, bien sea completa (100%) o sólo de forma parcial (50%, 40%, 30%...)
   * El rating es un double (Ej: 4.5)
   * En cada iteración comprueba si cada índice del array es un número mayor o igual que uno (Ej: 4.5 - index 1 = 3.5)
   * Si lo es, todas esas estrellas estarán pintadas al 100%
   * Si no lo es, sólo pintarán el porcentaje real (4.5 - 4 = 0.5), en este caso sería un 50%
   * El resto, si los hay, serán un 0%, osea, las estrellas se verán vacías
   */
  stars = computed(() => {
    const rating = this.product()?.rating ?? 0;
    return Array.from({ length: 5 }, (_, index) =>
      (rating - index) >= 1
        ? 100
        : rating - index >= 0
          ? (rating - index) * 100
          : 0
    )
  })

  /**
   * Calcula los porcentajes que se verán en cada una de las barras que representan el número de estrellas de las reseñas (5, 4, 3...)
   * Se crea un nuevo array a través del array statistics, que contiene las valoraciones totales recibidas por el producto statistics[0] 
   * y la cantidad de valorciones de cada estrella recibidas, ordenadas en el array por su índice 
   * statistics[1] (1 estrella), statistics[2] (2 estrellas) y así sucesivamente
   * Después calcula y guarda en el array percentages el tanto por ciento de cada estrella calculado según el total y el número 
   * de valoraciones que ha recibido cada estrella
   * stats[i + 1] es para evitar añadir el total en el array, ya que se usa en la vista para mostrar las barras y, al ser stats[0] el que
   * muestra el total de votos de todas las valoraciones no quedaría bien porque aparecería una barra más en la vista con esa información
   */
  percentages = computed(() => {
    const stats: number[] = this.product()?.statistics;
    const total: number = stats[0];
    return Array.from({ length: 5 }, (_, i) => (stats[i + 1] / total) * 100).reverse();
  });

  /**
   * Compone el array reviewsFiltered, que guarda todas las reseñas que se van a mostrar en la vista
   * También compone y guarda el array starColors, donde las cinco estrellas de cada reseña 
   * irán pintadas o vacías en función de la valoración que haya recibido cada reseña
   */
  reviewsFiltered = computed(() => {
    return this.ratingResponses()
      .map(review => ({
        ...review,
        starColors: Array.from(
          { length: 5 },
          (_, i) => i < review.stars
            ? '#645FEC'
            : 'transparent')
      }
      ))
  });

  /**
   * Sirve para buscar únicamente las reseñas de una determinada cantidad de estrellas (5, 4, 3...)
   * Si se clica dos veces sobre la misma barra de estadísticas se resetea a null y la búsqueda pasa a ser de todo tipo de stars 
   * En la primera linea de la función setea el signal selectedStars() para realizar la búsqueda filtrada o sin filtrar
   */
  setSelectedStars(selectedStars: number) {
    selectedStars === this.selectedStars() ? this.selectedStars.set(null) : this.selectedStars.set(selectedStars);
    this.paginator()?.findItems(0);
  }

  /**
   * Obtiene las reseñas de un producto
   * Sirve tanto para filtrar por número de estrellas como para buscarlas sin filtrar
   * El parámetro stars sólo se añade cuando hemos seleccionado filtrarlas
   */
  getReviews() {
    let params = new HttpParams()
      .set('page', this.paginator()?.calculatedPage())
      .set('size', 5);
    if (this.selectedStars()) params = params.set('stars', this.selectedStars());
    this.httpClient.get<Page<RatingResponse>>(`/api/ratings/reviews-filtered/${this.product()?.id}`, { params }).subscribe(response => {
      this.assignData(response);
      this.paginator()?.calculateElementsRange();
      this.paginator()?.calculatePageRange();
    })
  }

  assignData(response: Page<RatingResponse>) {
    this.ratingResponses.set(response.content);
    this.paginator()?.numberOfPage.set(response.number);
    this.paginator()?.totalPages.set(response.totalPages);
    this.paginator()?.totalElements.set(response.totalElements);
  }

  goToDetail(productId: number) {
    this.router.navigate(['/detail', productId]);
  }

}
