import { TestBed } from '@angular/core/testing';

import { HardwareRequest } from './hardware-request';

describe('HardwareRequest', () => {
  let service: HardwareRequest;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(HardwareRequest);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
