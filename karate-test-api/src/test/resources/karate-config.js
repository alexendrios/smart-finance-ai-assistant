function fn() {

  var env = karate.env || 'local';

  karate.log('Karate Environment:', env);

  var config = {
    env: env
  };

  // ===========================
  // Configuração dos ambientes
  // ===========================

  switch (env) {
    case 'local':
      config.apiUrl = 'http://localhost:8080';
      break;

    case 'hml':
      config.apiUrl = 'https://hml-api.smartfinance.com';
      break;

    case 'prod':
      config.apiUrl = 'https://api.smartfinance.com';
      break;

    default:
      karate.log('Ambiente desconhecido. Utilizando LOCAL.');
      config.apiUrl = 'http://localhost:8080';
  }

  // ===========================
  // Usuário de testes
  // Pode ser sobrescrito via:
  // -Dtest.user.email
  // -Dtest.user.password
  // ===========================

  config.testUser = {
    email: karate.properties['test.user.email'] || 'admin@smartfinance.com',
    password: karate.properties['test.user.password'] || 'Admin@123'
  };

  // ===========================
  // Configurações Globais
  // ===========================

  karate.configure('connectTimeout', 10000);
  karate.configure('readTimeout', 15000);

  karate.configure('ssl', true);

  if (env === 'local') {
    karate.configure('logPrettyRequest', true);
    karate.configure('logPrettyResponse', true);
  }

  // ===========================
  // Login único para toda suíte
  // ===========================

  var auth = karate.callSingle('classpath:features/auth/login.feature', config);
  karate.log('AUTH =', auth);
  config.accessToken = auth.accessToken;
  config.refreshToken = auth.refreshToken;

  karate.log('AUTH =', auth);
  karate.log('ACCESS =', auth.accessToken);
  karate.log('tokenType =', auth.tokenType);

  karate.log('Access Token carregado com sucesso.');

  return config;
}