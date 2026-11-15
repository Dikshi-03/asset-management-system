import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BulkAssetUpload } from './bulk-asset-upload';

describe('BulkAssetUpload', () => {
  let component: BulkAssetUpload;
  let fixture: ComponentFixture<BulkAssetUpload>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BulkAssetUpload],
    }).compileComponents();

    fixture = TestBed.createComponent(BulkAssetUpload);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
