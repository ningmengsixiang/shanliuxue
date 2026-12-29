import { preferences } from '@kit.ArkData';
import { common } from '@kit.AbilityKit';

export class SlxSession {
  private static pref: preferences.Preferences | null = null;
  static token: string = '';
  static phone: string = '';
  static apiBase: string = 'http://10.0.2.2:8086';

  static init(context: common.UIAbilityContext): void {
    try {
      SlxSession.pref = preferences.getPreferencesSync(context, { name: 'slx_native_session' });
      SlxSession.token = SlxSession.pref.getSync('token', '') as string;
      SlxSession.phone = SlxSession.pref.getSync('phone', '') as string;
      const savedBase = SlxSession.pref.getSync('apiBase', '') as string;
      if (savedBase.length > 0) {
        SlxSession.apiBase = savedBase;
      }
    } catch (e) {
      SlxSession.token = '';
      SlxSession.phone = '';
    }
  }

  static isLoggedIn(): boolean {
    return SlxSession.token.length > 0;
  }

  static save(token: string, phone: string): void {
    SlxSession.token = token;
    SlxSession.phone = phone;
    if (SlxSession.pref !== null) {
      SlxSession.pref.putSync('token', token);
      SlxSession.pref.putSync('phone', phone);
      SlxSession.pref.putSync('apiBase', SlxSession.apiBase);
      SlxSession.pref.flush();
    }
  }

  static logout(): void {
    SlxSession.token = '';
    SlxSession.phone = '';
    if (SlxSession.pref !== null) {
      SlxSession.pref.putSync('token', '');
      SlxSession.pref.putSync('phone', '');
      SlxSession.pref.flush();
    }
  }
}
