import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { BehaviorSubject } from 'rxjs';
import { Task } from '../../../shared/models/task.model';
import TaskDetailComponent from './task-detail.component';

describe('Task detail duplication', () => {
  const task = { id: 'source', canManage: true } as Task;
  let component: TaskDetailComponent;
  let http: HttpTestingController;
  let router: Router;
  let routeParams: BehaviorSubject<ReturnType<typeof convertToParamMap>>;

  beforeEach(() => {
    routeParams = new BehaviorSubject(convertToParamMap({ id: 'source' }));
    TestBed.configureTestingModule({
      imports: [TaskDetailComponent],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting(),
        { provide: ActivatedRoute, useValue: { paramMap: routeParams } }],
    });
    component = TestBed.createComponent(TaskDetailComponent).componentInstance;
    component.task = task;
    component.showOptionsMenu = true;
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends one request while pending and navigates using the saved copy ID', () => {
    component.duplicateTask();
    component.duplicateTask();
    expect(component.isDuplicatingTask).toBe(true);
    const request = http.expectOne(req => req.method === 'POST' && req.url.endsWith('/tasks/source/duplicate'));
    expect(request.request.body).toBeNull();
    request.flush({ id: 'copy' });
    expect(component.isDuplicatingTask).toBe(false);
    expect(component.showOptionsMenu).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['/tasks', 'copy']);
  });

  it('shows a retry message when the request fails', () => {
    component.duplicateTask();
    http.expectOne(req => req.url.endsWith('/tasks/source/duplicate')).flush(null, { status: 403, statusText: 'Forbidden' });
    expect(component.isDuplicatingTask).toBe(false);
    expect(component.actionMessage).toContain('Could not duplicate task');
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('loads the copy and its checklist when Angular reuses the task route', () => {
    component.ngOnInit();
    http.expectOne(req => req.url.endsWith('/tasks/source')).flush(null, { status: 404, statusText: 'Not Found' });
    routeParams.next(convertToParamMap({ id: 'copy' }));
    http.expectOne(req => req.url.endsWith('/tasks/copy')).flush({ id: 'copy', subtasks: [{ id: 'new-subtask' }] });
    http.expectOne(req => req.url.endsWith('/tasks/copy/comments')).flush(null, { status: 404, statusText: 'Not Found' });
    expect(component.task?.id).toBe('copy');
    expect(component.subtasks[0].id).toBe('new-subtask');
  });
});
