import { Component, effect, inject, signal, viewChild } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { OrderResponse } from '../../shared/models/OrderResponse';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ProductResponse } from '../../shared/models/ProductResponse';
import { OrderStatus } from '../../shared/enums/OrderStatus';
import { UpbuttonComponent } from '../../layout/upbutton/upbutton.component';
import { Chat } from '../../layout/chat/chat';
import { Dateselector } from '../../layout/dateselector/dateselector';
import { RangeSearch } from '../../shared/models/RangeSearch';
import { Page } from '../../shared/models/Page';
import { Paginator } from '../../layout/paginator/paginator';

@Component({
  selector: 'app-orders',
  imports: [
    Dateselector,
    UpbuttonComponent,
    CommonModule,
    Chat,
    Paginator
  ],
  templateUrl: './orders.html',
  styleUrl: './orders.css',
})
export class Orders {

  httpClient = inject(HttpClient);
  router = inject(Router);

  dateSelector = viewChild(Dateselector);
  paginator = viewChild(Paginator);
  
  OrderStatus = OrderStatus;

  orders = signal<OrderResponse[] | null>(null);
  openIndex = signal<number | null>(0);
  totalElements = signal<number | null>(null);

  rangeSearch: RangeSearch = {
    start: '',
    end: ''
  }

  constructor() {
    effect(() => {
      const [start, end] = this.dateSelector().dates();
      this.rangeSearch.start = start;
      this.rangeSearch.end = end;
      let params = new HttpParams()
        .set('page', 0)
        .set('size', 5)
        .set('sort', 'updatedDate,desc');
      if (start) params = params.set('start', start);
      if (end) params = params.set('end', end);
      this.httpClient.get<Page<OrderResponse>>('/api/orders/order-response', { params }).subscribe(response => {
        this.assignData(response);
        this.paginator()?.calculatePageRange();
        this.orders.set(response.content);
      });
    })
    effect(() => {
      this.paginator()?.pageable()?.page;
      this.findOrders();
    })
    effect(() => {
      this.paginator()?.showHint.set(false);
      this.dateSelector()?.showHint.set(false);
    })
  }

  toggle(index: number) {
    this.openIndex.set(this.openIndex() === index ? null : index);
  }

  sendState(order: OrderResponse, product: ProductResponse) {
    this.router.navigate(['/rating'], {
      state: {
        order: order,
        product: product
      }
    });
  }

  /** 
   * Sirve para buscar los pedidos según el número de página de los resultados del paginador
   */
  findOrders() {
    let params = new HttpParams()
      .set('page', this.paginator()?.calculatedPage())
      .set('size', 5)
      .set('sort', 'createdDate,desc');
    if (this.rangeSearch.start) params = params.set('start', this.rangeSearch.start)
    if (this.rangeSearch.end) params = params.set('end', this.rangeSearch.end);
    this.httpClient.get<Page<OrderResponse>>('/api/orders/order-response', { params }).subscribe(response => {
      this.orders.set(response.content);
      this.assignData(response);
      this.paginator()?.calculatePageRange();
    })
  }

  assignData(response: Page<OrderResponse>) {
    this.paginator()?.numberOfPage.set(response.number);
    this.paginator()?.totalPages.set(response.totalPages);
    this.paginator()?.totalElements.set(response.totalElements);
  }

  goToDetail(id: number) {
    this.router.navigate(['/detail', id]);
  }
}




