import { Component, computed, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
  type ValidatorFn,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { CompanyApi } from '../../../core/services/company-api.service';
import { InternshipApi } from '../../../core/services/internship-api.service';
import { ToastService } from '../../../core/services/toast.service';
import { Icon } from '../../../shared/components/icon/icon';
import { Loading } from '../../../shared/components/loading/loading';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { normalizeApiError } from '../../../shared/models/api-error';
import { I18nService } from '../../../core/i18n/i18n.service';
import type {
  Company,
  IndustrialSupervisorOption,
  Internship,
  InternshipLocation,
  InternshipType,
  SupervisionAssignmentOption,
} from '../../../shared/models/api.models';
import { LABELS } from '../../../shared/models/labels';

interface InternshipFormValue {
  title: string;
  description: string;
  startDate: string;
  endDate: string;
  type: InternshipType;
  location: InternshipLocation;
  companyId: number | null;
  supervisionId: number | null;
  industrialSupervisorId: number | null;
}

type FieldName = keyof InternshipFormValue;

function requiresAcademicSupervision(location: InternshipLocation, type: InternshipType): boolean {
  return location === 'UNIVERSITY' || type === 'PFA' || type === 'PFE';
}

/** Règles de la matrice type/lieu, sans toucher au contrat REST. */
function internshipMatrixValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = control.getRawValue() as InternshipFormValue;
    const errors: ValidationErrors = {};

    if (value.startDate && value.endDate && value.endDate < value.startDate) {
      errors['endDateBeforeStart'] = true;
    }

    if (value.location === 'COMPANY') {
      if (value.companyId == null) {
        errors['companyRequired'] = true;
      }
      if (value.industrialSupervisorId == null) {
        errors['industrialSupervisorRequired'] = true;
      }
      if (requiresAcademicSupervision(value.location, value.type) && value.supervisionId == null) {
        errors['supervisionRequired'] = true;
      }
      if (!requiresAcademicSupervision(value.location, value.type) && value.supervisionId != null) {
        errors['supervisionForbidden'] = true;
      }
    } else if (value.location === 'UNIVERSITY') {
      if (value.companyId != null) {
        errors['companyForbidden'] = true;
      }
      if (value.industrialSupervisorId != null) {
        errors['industrialSupervisorForbidden'] = true;
      }
      if (value.supervisionId == null) {
        errors['supervisionRequired'] = true;
      }
    }

    return Object.keys(errors).length > 0 ? errors : null;
  };
}

@Component({
  selector: 'app-student-internship-form',
  imports: [ReactiveFormsModule, RouterLink, Icon, Loading, PageHeader],
  template: `
    <app-page-header
      [title]="i18n.msgs().page.studentInternshipForm.title"
      [subtitle]="i18n.msgs().page.studentInternshipForm.subtitle"
    >
      <a class="btn btn--ghost btn--sm" [routerLink]="backLink()">
        <app-icon name="back" /> {{ i18n.labelOf(LABELS[i18n.currentLang()].button, 'cancel') }}
      </a>
    </app-page-header>

    @if (loading()) {
      <app-loading />
    } @else {
      @if (error()) {
        <div class="alert alert--error mb-4" role="alert">
          <app-icon name="warning" />
          <div class="alert__body">{{ error() }}</div>
        </div>
      }

      @if (blocked()) {
        <div class="alert alert--warning mb-4" role="status">
          <app-icon name="info" />
          <div class="alert__body">{{ i18n.msgs().page.studentInternshipForm.errors.notDraft }}</div>
        </div>
      }

      <div class="card">
        <div class="card__body">
          <form class="form" [formGroup]="form" (ngSubmit)="submit()" novalidate>
            <div class="grid grid--2">
              <div class="field">
                <label class="field__label" for="title">{{ i18n.msgs().page.studentInternshipForm.fields.title }} <span class="req">*</span></label>
                <input class="input" id="title" formControlName="title" maxlength="200" />
                @if (fieldError('title'); as message) {
                  <span class="field__error">{{ message }}</span>
                }
              </div>
              <div class="field">
                <label class="field__label" for="description">{{ i18n.msgs().page.studentInternshipForm.fields.description }}</label>
                <textarea class="textarea" id="description" formControlName="description"></textarea>
                @if (fieldError('description'); as message) {
                  <span class="field__error">{{ message }}</span>
                }
              </div>
              <div class="field">
                <label class="field__label" for="startDate">{{ i18n.msgs().page.studentInternshipForm.fields.startDate }} <span class="req">*</span></label>
                <input class="input" id="startDate" type="date" formControlName="startDate" />
                @if (fieldError('startDate'); as message) {
                  <span class="field__error">{{ message }}</span>
                }
              </div>
              <div class="field">
                <label class="field__label" for="endDate">{{ i18n.msgs().page.studentInternshipForm.fields.endDate }} <span class="req">*</span></label>
                <input class="input" id="endDate" type="date" formControlName="endDate" />
                @if (fieldError('endDate'); as message) {
                  <span class="field__error">{{ message }}</span>
                }
              </div>
              <div class="field">
                <label class="field__label" for="type">{{ i18n.msgs().page.studentInternshipForm.fields.type }} <span class="req">*</span></label>
                <select class="select" id="type" formControlName="type">
                  @for (type of types; track type) {
                    <option [value]="type">{{ typeLabel(type) }}</option>
                  }
                </select>
              </div>
              <div class="field">
                <label class="field__label" for="location">{{ i18n.msgs().page.studentInternshipForm.fields.location }} <span class="req">*</span></label>
                <select class="select" id="location" formControlName="location">
                  @for (location of locations; track location) {
                    <option [value]="location">{{ locationLabel(location) }}</option>
                  }
                </select>
              </div>
            </div>

            @if (isEdit) {
              @if (internship(); as item) {
                <dl class="kv">
                  <div>
                    <dt class="kv__label">{{ i18n.msgs().page.studentInternshipForm.fields.companyId }}</dt>
                    <dd class="kv__value">{{ item.companyName ?? '—' }}</dd>
                  </div>
                  <div>
                    <dt class="kv__label">{{ i18n.msgs().page.studentInternshipForm.fields.supervisionId }}</dt>
                    <dd class="kv__value">
                      {{ item.teacherFirstName }} {{ item.teacherLastName }}
                    </dd>
                  </div>
                  <div>
                    <dt class="kv__label">{{ i18n.msgs().page.studentInternshipForm.fields.industrialSupervisorId }}</dt>
                    <dd class="kv__value">{{ item.industrialSupervisorName ?? '—' }}</dd>
                  </div>
                </dl>
                <p class="field__hint mt-3">
                  {{ i18n.msgs().page.studentInternshipForm.hints.editOnlyTitleDescDates }}
                </p>
              }
            } @else {
              <div class="grid grid--2">
                @if (selectedLocation() === 'COMPANY') {
                  <div class="field">
                    <label class="field__label" for="companyId">{{ i18n.msgs().page.studentInternshipForm.fields.companyId }} <span class="req">*</span></label>
                    <select class="select" id="companyId" formControlName="companyId">
                      <option [ngValue]="null">{{ i18n.msgs().page.studentInternshipForm.fields.companyIdPlaceholder }}</option>
                      @for (company of companies(); track company.id) {
                        <option [ngValue]="company.id">{{ companyLabel(company) }}</option>
                      }
                    </select>
                    @if (fieldError('companyId'); as message) {
                      <span class="field__error">{{ message }}</span>
                    }
                  </div>
                  <div class="field">
                    <label class="field__label" for="industrialSupervisorId">
                      {{ i18n.msgs().page.studentInternshipForm.fields.industrialSupervisorId }} <span class="req">*</span>
                    </label>
                    <select class="select" id="industrialSupervisorId" formControlName="industrialSupervisorId">
                      <option [ngValue]="null">{{ i18n.msgs().page.studentInternshipForm.fields.industrialSupervisorPlaceholder }}</option>
                      @for (supervisor of industrialSupervisors(); track supervisor.id) {
                        <option [ngValue]="supervisor.id">{{ industrialSupervisorLabel(supervisor) }}</option>
                      }
                    </select>
                    @if (fieldError('industrialSupervisorId'); as message) {
                      <span class="field__error">{{ message }}</span>
                    }
                    <span class="field__hint">
                      {{ i18n.msgs().page.studentInternshipForm.hints.industrialSupervisor }}
                    </span>
                    @if (form.controls.companyId.value != null && industrialSupervisors().length === 0) {
                      <span class="field__hint">
                        {{ i18n.msgs().page.studentInternshipForm.hints.noIndustrialSupervisors }}
                      </span>
                    }
                  </div>
                }

                @if (requiresSupervision()) {
                  <div class="field">
                    <label class="field__label" for="supervisionId">
                      {{ i18n.msgs().page.studentInternshipForm.fields.supervisionId }} <span class="req">*</span>
                    </label>
                    <select class="select" id="supervisionId" formControlName="supervisionId">
                      <option [ngValue]="null">{{ i18n.msgs().page.studentInternshipForm.fields.supervisionIdPlaceholder }}</option>
                      @for (assignment of supervisionAssignments(); track assignment.id) {
                        <option [ngValue]="assignment.id">{{ supervisionLabel(assignment) }}</option>
                      }
                    </select>
                    @if (fieldError('supervisionId'); as message) {
                      <span class="field__error">{{ message }}</span>
                    }
                    <span class="field__hint">
                      {{ i18n.msgs().page.studentInternshipForm.hints.supervision }}
                    </span>
                    @if (supervisionAssignments().length === 0) {
                      <span class="field__hint">
                        {{ i18n.msgs().page.studentInternshipForm.hints.noSupervisionAssignment }}
                      </span>
                    }
                  </div>
                }
              </div>
            }
            <p class="field__hint mt-3">
                @if (selectedLocation() === 'UNIVERSITY') {
                  {{ i18n.msgs().page.studentInternshipForm.hints.universityNoCompany }}
                } @else if (requiresSupervision()) {
                  {{ i18n.msgs().page.studentInternshipForm.hints.companyPfaPfe }}
                } @else {
                  {{ i18n.msgs().page.studentInternshipForm.hints.companyInitialPerfectionnement }}
                }
              </p>
            <div class="row mt-4">
              <button class="btn btn--primary" type="submit" [disabled]="submitting() || blocked()">
                @if (submitting()) {
                  <span class="spinner" aria-hidden="true"></span>
                  {{ i18n.msgs().page.studentInternshipForm.buttons.submit }}
                } @else {
                  {{ i18n.msgs().page.studentInternshipForm.buttons.submit }}
                }
              </button>
              <a class="btn btn--ghost" [routerLink]="backLink()">{{ i18n.labelOf(LABELS[i18n.currentLang()].button, 'cancel') }}</a>
            </div>
          </form>
        </div>
      </div>
    }
  `
})
export class StudentInternshipForm {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);
  private readonly internshipApi = inject(InternshipApi);
  private readonly companyApi = inject(CompanyApi);

  protected readonly editId = Number(this.route.snapshot.paramMap.get('id')) || null;
  protected readonly isEdit = this.editId !== null;
  private readonly i18n = inject(I18nService);

  /** Exposed for template use. */
  protected readonly LABELS = LABELS;

  protected readonly types: InternshipType[] = ['INITIAL', 'PERFECTIONNEMENT', 'PFA', 'PFE'];
  protected readonly locations: InternshipLocation[] = ['COMPANY', 'UNIVERSITY'];
  protected readonly typeLabel = (type: InternshipType): string =>
    this.i18n.labelOf(LABELS[this.i18n.currentLang()].internshipType, type);
  protected readonly locationLabel = (location: InternshipLocation): string =>
    this.i18n.labelOf(LABELS[this.i18n.currentLang()].internshipLocation, location);

  protected readonly loading = signal(true);
  protected readonly submitting = signal(false);
  protected readonly blocked = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly fieldErrors = signal<Record<string, string>>({});
  protected readonly submitAttempted = signal(false);
  protected readonly internship = signal<Internship | null>(null);
  protected readonly companies = signal<Company[]>([]);
  protected readonly supervisionAssignments = signal<SupervisionAssignmentOption[]>([]);
  protected readonly industrialSupervisors = signal<IndustrialSupervisorOption[]>([]);

  protected readonly form = this.fb.group(
    {
      title: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(200)]),
      description: this.fb.nonNullable.control(''),
      startDate: this.fb.nonNullable.control('', Validators.required),
      endDate: this.fb.nonNullable.control('', Validators.required),
      type: this.fb.nonNullable.control<InternshipType>('PFA', Validators.required),
      location: this.fb.nonNullable.control<InternshipLocation>('UNIVERSITY', Validators.required),
      companyId: this.fb.control<number | null>(null),
      supervisionId: this.fb.control<number | null>(null),
      industrialSupervisorId: this.fb.control<number | null>(null),
    },
    { validators: [internshipMatrixValidator()] },
  );

  protected readonly backLink = computed(() =>
    this.editId === null ? '/student/internships' : ['/student/internships', this.editId],
  );

  protected selectedLocation(): InternshipLocation {
    return this.form.controls.location.value;
  }

  protected selectedType(): InternshipType {
    return this.form.controls.type.value;
  }

  protected requiresSupervision(): boolean {
    return requiresAcademicSupervision(this.selectedLocation(), this.selectedType());
  }

  protected companyLabel(company: Company): string {
    return company.registrationNumber
      ? `${company.name} · ${company.registrationNumber}`
      : company.name;
  }

  protected industrialSupervisorLabel(supervisor: IndustrialSupervisorOption): string {
    const detail = supervisor.position ?? supervisor.email;
    return detail ? `${supervisor.name} · ${detail}` : supervisor.name;
  }

  protected supervisionLabel(assignment: SupervisionAssignmentOption): string {
    const teacherName = [assignment.teacherFirstName, assignment.teacherLastName]
      .filter((part): part is string => Boolean(part))
      .join(' ');
    return teacherName ? `${teacherName} · ${assignment.academicYear}` : String(assignment.academicYear);
  }

  protected fieldError(name: FieldName): string | null {
    const control = this.form.controls[name];
    if (!this.submitAttempted() && !control.touched && !control.dirty) {
      return null;
    }
    const apiError = this.fieldErrors()[name];
    if (apiError) {
      return apiError;
    }
    const v = this.i18n.msgs().page.studentInternshipForm.validation;
    const f = this.i18n.msgs().page.studentInternshipForm.fields;
    switch (name) {
      case 'title':
        if (control.hasError('required')) return v.titleRequired;
        if (control.hasError('maxlength')) return v.titleMaxlength;
        return null;
      case 'startDate':
        return control.hasError('required') ? v.startDateRequired : null;
      case 'endDate':
        if (control.hasError('required')) return v.endDateRequired;
        return this.form.hasError('endDateBeforeStart') ? v.endDateBeforeStart : null;
      case 'companyId':
        if (this.form.hasError('companyRequired')) return v.companyIdRequired;
        return this.form.hasError('companyForbidden') ? v.companyIdForbidden : null;
      case 'industrialSupervisorId':
        if (this.form.hasError('industrialSupervisorRequired')) return v.industrialSupervisorIdRequired;
        return this.form.hasError('industrialSupervisorForbidden') ? v.industrialSupervisorIdForbidden : null;
      case 'supervisionId':
        if (this.form.hasError('supervisionRequired')) return v.supervisionIdRequired;
        return this.form.hasError('supervisionForbidden') ? v.supervisionIdForbidden : null;
      default:
        return null;
    }
  }

  protected async submit(): Promise<void> {
    if (this.submitting() || this.blocked()) {
      return;
    }
    this.submitAttempted.set(true);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);
    this.fieldErrors.set({});
    try {
      if (this.isEdit && this.editId !== null) {
        const value = this.form.getRawValue();
        const updated = await firstValueFrom(
          this.internshipApi.update(this.editId, {
            title: value.title.trim(),
            description: value.description.trim() || null,
            startDate: value.startDate,
            endDate: value.endDate,
          }),
        );
        this.toast.success(this.i18n.msgs().toast.internshipUpdated);
        await this.router.navigate(['/student/internships', updated.id]);
      } else {
        const created = await firstValueFrom(this.internshipApi.create(this.createPayload()));
        this.toast.success(this.i18n.msgs().toast.internshipCreated);
        await this.router.navigate(['/student/internships', created.id]);
      }
    } catch (error) {
      const normalized = normalizeApiError(error);
      this.error.set(normalized.message);
      this.fieldErrors.set(normalized.fieldErrors);
    } finally {
      this.submitting.set(false);
    }
  }

  private createPayload() {
    const value = this.form.getRawValue();
    return {
      title: value.title.trim(),
      description: value.description.trim() || null,
      startDate: value.startDate,
      endDate: value.endDate,
      type: value.type,
      location: value.location,
      companyId: value.location === 'COMPANY' ? value.companyId : null,
      supervisionId: requiresAcademicSupervision(value.location, value.type)
        ? value.supervisionId
        : null,
      industrialSupervisorId:
        value.location === 'COMPANY' ? value.industrialSupervisorId : null,
    };
  }

  private async loadCatalog(): Promise<void> {
    const studentId = this.auth.user()?.userId;
    if (!studentId) {
      this.error.set(this.i18n.msgs().page.studentInternshipForm.sessionMissing);
      this.loading.set(false);
      return;
    }
    try {
      const [companies, supervisionAssignments] = await Promise.all([
        firstValueFrom(this.companyApi.list()),
        firstValueFrom(this.internshipApi.listSupervisionOptions()),
      ]);
      this.companies.set(companies);
      this.supervisionAssignments.set(supervisionAssignments);
      this.form.updateValueAndValidity({ emitEvent: false });
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.loading.set(false);
    }
  }

  private onMatrixChange(): void {
    if (this.isEdit) {
      return;
    }
    const value = this.form.getRawValue();
    if (value.location !== 'COMPANY') {
      this.form.controls.companyId.setValue(null, { emitEvent: false });
      this.form.controls.industrialSupervisorId.setValue(null, { emitEvent: false });
      this.industrialSupervisors.set([]);
    }
    if (!requiresAcademicSupervision(value.location, value.type)) {
      this.form.controls.supervisionId.setValue(null, { emitEvent: false });
    }
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  private onCompanyChange(companyId: number | null): void {
    if (this.isEdit || this.form.controls.location.value !== 'COMPANY') {
      return;
    }
    this.form.controls.industrialSupervisorId.setValue(null, { emitEvent: false });
    this.industrialSupervisors.set([]);
    if (companyId == null) {
      this.form.updateValueAndValidity({ emitEvent: false });
      return;
    }
    void this.loadIndustrialSupervisors(Number(companyId));
  }

  private async loadIndustrialSupervisors(companyId: number): Promise<void> {
    try {
      const supervisors = await firstValueFrom(
        this.internshipApi.listIndustrialSupervisors(companyId),
      );
      if (this.form.controls.companyId.value === companyId) {
        this.industrialSupervisors.set(supervisors);
      }
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.form.updateValueAndValidity({ emitEvent: false });
    }
  }

  private async loadInternship(id: number): Promise<void> {
    try {
      const internship = await firstValueFrom(this.internshipApi.get(id));
      this.internship.set(internship);
      this.form.patchValue({
        title: internship.title,
        description: internship.description ?? '',
        startDate: internship.startDate,
        endDate: internship.endDate,
        type: internship.type,
        location: internship.location,
        companyId: internship.companyId,
        supervisionId: internship.supervisionId,
        industrialSupervisorId: internship.industrialSupervisorId,
      });
      if (internship.status !== 'DRAFT') {
        this.blocked.set(true);
        this.form.disable({ emitEvent: false });
      } else {
        this.form.controls.type.disable({ emitEvent: false });
        this.form.controls.location.disable({ emitEvent: false });
        this.form.controls.companyId.disable({ emitEvent: false });
        this.form.controls.supervisionId.disable({ emitEvent: false });
        this.form.controls.industrialSupervisorId.disable({ emitEvent: false });
      }
      this.form.markAsPristine();
      this.form.markAsUntouched();
      this.form.updateValueAndValidity({ emitEvent: false });
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.loading.set(false);
    }
  }

  constructor() {
    if (this.isEdit && this.editId !== null) {
      this.loadInternship(this.editId);
    } else {
      this.form.controls.location.valueChanges.subscribe(() => this.onMatrixChange());
      this.form.controls.type.valueChanges.subscribe(() => this.onMatrixChange());
      this.form.controls.companyId.valueChanges.subscribe((companyId) => {
        this.onCompanyChange(companyId);
      });
      this.loadCatalog();
    }
  }
}