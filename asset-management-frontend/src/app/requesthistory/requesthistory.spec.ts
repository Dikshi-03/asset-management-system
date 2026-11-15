import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Requesthistory } from './requesthistory';

describe('Requesthistory', () => {
  let component: Requesthistory;
  let fixture: ComponentFixture<Requesthistory>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Requesthistory],
    }).compileComponents();

    fixture = TestBed.createComponent(Requesthistory);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
