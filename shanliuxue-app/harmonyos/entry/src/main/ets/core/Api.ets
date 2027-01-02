import { http } from '@kit.NetworkKit';
import { preferences } from '@kit.ArkData';
import { common } from '@kit.AbilityKit';
import { ApiResult, BootstrapData, CollectionItem, CommentItem, LoginData, Major, MessageItem, OrderItem, PageData, Post, SchoolListItem, StudentItem, SummaryData, Teacher, TeacherOverview, University, UserInfo, AgreementItem, BoardItem, CaseItem, LectureItem, CreditProjectItem, ServicePlanItem, OtherTestItem, MallHomeData, PointsData, RemittanceData, AiHomeData, AiSessionItem, AiSendData, TranslationItem, HotData, AppointmentItem, RateEntryData } from './Models';
import { SlxSession } from './Session';

export const CLIENT_ID: string = 'e5cd7e4891bf95d1d19206ce24a7b32e';

export class SlxApi {
  private static async request<T>(method: http.RequestMethod, path: string, body?: Object, auth: boolean = true): Promise<ApiResult<T>> {
    const httpRequest = http.createHttp();
    const headers: Record<string, string> = {
      'clientid': CLIENT_ID,
      'Accept': 'application/json'
    };
    if (body !== undefined) {
      headers['Content-Type'] = 'application/json; charset=UTF-8';
    }
    if (auth && SlxSession.token.length > 0) {
      headers['Authorization'] = 'Bearer ' + SlxSession.token;
    }
    const options: http.HttpRequestOptions = {
      method: method,
      header: headers,
      connectTimeout: 15000,
      readTimeout: 15000,
      expectDataType: http.HttpDataType.STRING
    };
    if (body !== undefined) {
      options.extraData = JSON.stringify(body);
    }
    try {
      const url = SlxSession.apiBase.replace(/\/+$/, '') + path;
      const resp = await httpRequest.request(url, options);
      if (resp.responseCode < 200 || resp.responseCode >= 300) {
        return { code: resp.responseCode, msg: '服务异常（' + resp.responseCode + '）' };
      }
      const parsed = JSON.parse(resp.result as string) as ApiResult<T>;
      if (parsed.code === 401 && auth) {
        SlxSession.logout();
      }
      return parsed;
    } catch (e) {
      return { code: 0, msg: '无法连接后端，请检查网络与接口地址' };
    } finally {
      httpRequest.destroy();
    }
  }

  static get<T>(path: string, auth: boolean = true): Promise<ApiResult<T>> {
    return SlxApi.request<T>(http.RequestMethod.GET, path, undefined, auth);
  }

  static post<T>(path: string, body: Object, auth: boolean = true): Promise<ApiResult<T>> {
    return SlxApi.request<T>(http.RequestMethod.POST, path, body, auth);
  }

  static put<T>(path: string, body: Object, auth: boolean = true): Promise<ApiResult<T>> {
    return SlxApi.request<T>(http.RequestMethod.PUT, path, body, auth);
  }

  static del<T>(path: string, auth: boolean = true): Promise<ApiResult<T>> {
    return SlxApi.request<T>(http.RequestMethod.DELETE, path, undefined, auth);
  }

  static sendSmsCode(phone: string): Promise<ApiResult<Object>> {
    const body: Record<string, string> = { 'phone': phone, 'scene': 'LOGIN' };
    return SlxApi.post<Object>('/app/auth/sms-codes', body, false);
  }

  static login(phone: string, code: string, agreementIds: string[]): Promise<ApiResult<LoginData>> {
    const body: Record<string, Object> = {
      'phone': phone,
      'code': code,
      'agreementVersionIds': agreementIds
    };
    return SlxApi.post<LoginData>('/app/auth/sms-login', body, false);
  }

  static getAgreements(): Promise<ApiResult<AgreementItem[]>> {
    return SlxApi.get<AgreementItem[]>('/app/agreements', false);
  }

  static getBootstrap(): Promise<ApiResult<BootstrapData>> {
    return SlxApi.get<BootstrapData>('/app/bootstrap');
  }

  static getHome(): Promise<ApiResult<Object>> {
    return SlxApi.get<Object>('/app/home');
  }

  static getUniversities(limit: number = 50): Promise<ApiResult<PageData<University>>> {
    return SlxApi.get<PageData<University>>('/app/universities?limit=' + limit);
  }

  static getUniversity(id: string): Promise<ApiResult<University>> {
    return SlxApi.get<University>('/app/universities/' + id);
  }

  static getMajors(limit: number = 50): Promise<ApiResult<PageData<Major>>> {
    return SlxApi.get<PageData<Major>>('/app/majors?limit=' + limit);
  }

  static getTeachers(limit: number = 50): Promise<ApiResult<PageData<Teacher>>> {
    return SlxApi.get<PageData<Teacher>>('/app/teachers?limit=' + limit);
  }

  static getPosts(limit: number = 50): Promise<ApiResult<PageData<Post>>> {
    return SlxApi.get<PageData<Post>>('/app/community/posts?limit=' + limit);
  }

  static getPost(id: string): Promise<ApiResult<Post>> {
    return SlxApi.get<Post>('/app/community/posts/' + id);
  }

  static getComments(id: string): Promise<ApiResult<PageData<CommentItem>>> {
    return SlxApi.get<PageData<CommentItem>>('/app/community/posts/' + id + '/comments?limit=50');
  }

  static reactPost(id: string, liked: boolean): Promise<ApiResult<Object>> {
    const body: Record<string, boolean> = { 'liked': liked };
    return SlxApi.put<Object>('/app/community/posts/' + id + '/reaction', body);
  }

  static getCollections(): Promise<ApiResult<PageData<CollectionItem>>> {
    return SlxApi.get<PageData<CollectionItem>>('/app/me/collections?kind=university&limit=100');
  }

  static addFavorite(id: string): Promise<ApiResult<Object>> {
    return SlxApi.put<Object>('/app/me/collections/university/' + id, {});
  }

  static removeFavorite(id: string): Promise<ApiResult<Object>> {
    return SlxApi.del<Object>('/app/me/collections/university/' + id);
  }

  static addSchoolList(id: string): Promise<ApiResult<Object>> {
    const body: Record<string, string> = { 'universityId': id };
    return SlxApi.post<Object>('/app/me/school-list', body);
  }

  static getSchoolList(): Promise<ApiResult<PageData<SchoolListItem>>> {
    return SlxApi.get<PageData<SchoolListItem>>('/app/me/school-list');
  }

  static getMessages(): Promise<ApiResult<PageData<MessageItem>>> {
    return SlxApi.get<PageData<MessageItem>>('/app/messages?limit=50');
  }

  static markMessageRead(id: string): Promise<ApiResult<Object>> {
    return SlxApi.put<Object>('/app/messages/' + id + '/read', {});
  }

  static markAllRead(): Promise<ApiResult<Object>> {
    return SlxApi.post<Object>('/app/messages/read-all', {});
  }

  static getSummary(): Promise<ApiResult<SummaryData>> {
    return SlxApi.get<SummaryData>('/app/me/summary');
  }

  static getOrders(): Promise<ApiResult<PageData<OrderItem>>> {
    return SlxApi.get<PageData<OrderItem>>('/app/orders?limit=10');
  }

  static getTeacherOverview(): Promise<ApiResult<TeacherOverview>> {
    return SlxApi.get<TeacherOverview>('/app/teacher/overview');
  }

  static getTeacherStudents(): Promise<ApiResult<PageData<StudentItem>>> {
    return SlxApi.get<PageData<StudentItem>>('/app/teacher/students?limit=20');
  }

  static switchIdentity(identity: string): Promise<ApiResult<UserInfo>> {
    const body: Record<string, Object> = { 'identity': identity, 'confirm': true };
    return SlxApi.put<UserInfo>('/app/me/identity', body);
  }

  // ---- 全量业务模块接口（对齐 H5 / Android） ----
  static getRankingBoards(): Promise<ApiResult<PageData<BoardItem>>> { return SlxApi.get<PageData<BoardItem>>('/app/ranking-boards?limit=50'); }
  static getCases(): Promise<ApiResult<PageData<CaseItem>>> { return SlxApi.get<PageData<CaseItem>>('/app/cases?limit=100'); }
  static getLectures(): Promise<ApiResult<PageData<LectureItem>>> { return SlxApi.get<PageData<LectureItem>>('/app/lectures?limit=100'); }
  static getCreditProjects(): Promise<ApiResult<PageData<CreditProjectItem>>> { return SlxApi.get<PageData<CreditProjectItem>>('/app/credit-transfer/projects?limit=50'); }
  static getServicePlans(): Promise<ApiResult<PageData<ServicePlanItem>>> { return SlxApi.get<PageData<ServicePlanItem>>('/app/service-plans?limit=50'); }
  static getOtherTests(): Promise<ApiResult<PageData<OtherTestItem>>> { return SlxApi.get<PageData<OtherTestItem>>('/app/other-tests?limit=50'); }
  static getMallHome(): Promise<ApiResult<MallHomeData>> { return SlxApi.get<MallHomeData>('/app/mall/home'); }
  static addCartItem(goodsId: string): Promise<ApiResult<Object>> { const body: Record<string, Object> = { 'goodsId': goodsId, 'quantity': 1 }; return SlxApi.post<Object>('/app/cart/items', body); }
  static getPoints(): Promise<ApiResult<PointsData>> { return SlxApi.get<PointsData>('/app/me/points'); }
  static checkin(): Promise<ApiResult<Object>> { return SlxApi.post<Object>('/app/me/checkins', {}); }
  static getRemittance(): Promise<ApiResult<RemittanceData>> { return SlxApi.get<RemittanceData>('/app/remittance/overview'); }
  static getAiHome(): Promise<ApiResult<AiHomeData>> { return SlxApi.get<AiHomeData>('/app/ai/home'); }
  static getAiSessions(): Promise<ApiResult<PageData<AiSessionItem>>> { return SlxApi.get<PageData<AiSessionItem>>('/app/ai/sessions?limit=20'); }
  static createAiSession(title: string): Promise<ApiResult<AiSessionItem>> { const body: Record<string, string> = { 'title': title }; return SlxApi.post<AiSessionItem>('/app/ai/sessions', body); }
  static sendAiMessage(sessionId: string, content: string): Promise<ApiResult<AiSendData>> { const body: Record<string, string> = { 'content': content, 'capability': 'TEXT' }; return SlxApi.post<AiSendData>('/app/ai/sessions/' + sessionId + '/messages', body); }
  static getTranslationConfig(): Promise<ApiResult<Object>> { return SlxApi.get<Object>('/app/translations/config'); }
  static getTranslationHistory(): Promise<ApiResult<PageData<TranslationItem>>> { return SlxApi.get<PageData<TranslationItem>>('/app/translations/history?limit=20'); }
  static translate(text: string, sourceLang: string, targetLang: string): Promise<ApiResult<TranslationItem>> { const body: Record<string, string> = { 'text': text, 'sourceLang': sourceLang, 'targetLang': targetLang, 'scene': 'GENERAL' }; return SlxApi.post<TranslationItem>('/app/translations', body); }
  static getHot(): Promise<ApiResult<HotData>> { return SlxApi.get<HotData>('/app/community/hot', false); }
  static createPost(title: string, bodyText: string, topicId: string): Promise<ApiResult<Object>> { const body: Record<string, Object> = { 'title': title, 'body': bodyText, 'category': 'EXPERIENCE', 'longForm': false }; if (topicId.length > 0) { body['topicIds'] = [topicId]; } return SlxApi.post<Object>('/app/community/posts', body); }
  static getAppointments(): Promise<ApiResult<PageData<AppointmentItem>>> { return SlxApi.get<PageData<AppointmentItem>>('/app/appointments?limit=50'); }
  static getRateEntry(): Promise<ApiResult<RateEntryData>> { return SlxApi.get<RateEntryData>('/app/rate-tests/entry'); }
  static getTeacherDetail(id: string): Promise<ApiResult<Teacher>> { return SlxApi.get<Teacher>('/app/teachers/' + id); }
  static followTeacher(id: string): Promise<ApiResult<Object>> { return SlxApi.put<Object>('/app/teachers/' + id + '/follow', {}); }
  static createAppointment(teacherId: string, grade: string, major: string, budget: string, expected: string): Promise<ApiResult<Object>> {
    const body: Record<string, Object> = {
      'teacherId': teacherId, 'identity': 'STUDENT', 'grade': grade, 'languageScore': 'IELTS 6.5', 'academicScore': '85',
      'schoolScore': '85', 'targetCountries': ['UK'], 'degree': 'MASTER', 'targetUniversityIds': [], 'major': major, 'budget': budget, 'expectedConsultAt': expected
    };
    return SlxApi.post<Object>('/app/appointments', body);
  }
  static submitRateTest(universityId: string, stage: string, academicType: string, academicValue: number, languageType: string, languageValue: number, budgetRange: string): Promise<ApiResult<Object>> {
    const academic: Record<string, Object> = { 'type': academicType, 'value': academicValue };
    const language: Record<string, Object> = { 'type': languageType, 'value': languageType === 'NONE' ? '' : languageValue };
    const body: Record<string, Object> = { 'universityId': universityId, 'applicationStage': stage, 'academic': academic, 'language': language, 'budgetRange': budgetRange };
    return SlxApi.post<Object>('/app/rate-tests', body);
  }
  static teacherStudentAction(id: string, action: string): Promise<ApiResult<Object>> { const body: Record<string, string> = {}; if (action === 'reject') { body['reason'] = '老师排期已满，建议预约其他时段'; } return SlxApi.post<Object>('/app/teacher/students/' + id + '/' + action, body); }
  static readAllMessages(): Promise<ApiResult<Object>> { return SlxApi.post<Object>('/app/messages/read-all', {}); }
}
