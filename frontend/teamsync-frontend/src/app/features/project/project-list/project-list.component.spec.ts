import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthStore } from '../../../store/auth.store';
import { Project } from '../../../shared/models/project.model';
import ProjectListComponent from './project-list.component';

describe('Project list duplication', () => {
  const project = { id: 'source', canManage: true } as Project;
  let component: ProjectListComponent;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ProjectListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([]),
        { provide: AuthStore, useValue: { getUser: () => ({ id: 'owner' }) } }],
    });
    component = TestBed.createComponent(ProjectListComponent).componentInstance;
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
  });

  afterEach(() => http.verify());

  it('sends a single duplication request and opens the saved copy', () => {
    component.duplicateProject(project, new Event('click'));
    component.duplicateProject(project, new Event('click'));
    const request = http.expectOne(req => req.url.endsWith('/projects/source/duplicate'));
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();
    expect(component.isProjectActionLoading).toBe(true);
    request.flush({ id: 'copy' });
    expect(component.isProjectActionLoading).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['/projects', 'copy']);
  });

  it('shows an error and clears loading when duplication is rejected', () => {
    component.duplicateProject(project, new Event('click'));
    http.expectOne(req => req.url.endsWith('/projects/source/duplicate'))
      .flush(null, { status: 403, statusText: 'Forbidden' });
    expect(component.isProjectActionLoading).toBe(false);
    expect(component.projectActionError).toBe('Project could not be duplicated.');
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
