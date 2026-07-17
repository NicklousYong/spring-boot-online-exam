// eslint-disable-next-line
import { UserLayout, BasicLayout, RouteView, BlankLayout, PageView } from '../layouts'
import { examList, examAdmin, questionAdmin } from '../core/icons'

export const asyncRouterMap = [

  {
    path: '/',
    name: 'index',
    component: BasicLayout,
    meta: { title: '在线考试系统' },
    redirect: '/dashboard/home',
    children: [
      // dashboard
      {
        path: '/dashboard',
        name: 'dashboard',
        redirect: '/dashboard/home',
        component: RouteView,
        hideChildrenInMenu: true,
        meta: { title: '首页', keepAlive: true, icon: 'home', permission: ['dashboard'] },
        children: [
          {
            path: '/dashboard/home',
            name: 'Workplace',
            component: () => import('../views/Home'),
            meta: { title: '简介', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },

      {
        path: '/exam-card',
        name: 'exam-card',
        redirect: '/list/exam-card',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '考试卡片', keepAlive: true, icon: examList, permission: ['exam-card'] },
        children: [
          {
            path: '/list/exam-card',
            name: 'ExamCardList',
            component: () => import('../views/list/ExamCardList'),
            meta: { title: '考试卡片列表', keepAlive: true, permission: ['exam-card'] }
          }
        ]
      },
      {
        path: '/question-admin',
        name: 'question-admin',
        redirect: '/list/question-table-list',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '问题管理', keepAlive: true, icon: questionAdmin, permission: ['question-admin'] },
        children: [
          {
            path: '/list/question-table-list',
            name: 'QuestionTableListWrapper',
            hideChildrenInMenu: true,
            component: () => import('../views/list/QuestionTableList'),
            meta: { title: '问题列表', keepAlive: true, permission: ['question-admin'] }
          }
        ]
      },
      {
        path: '/tag-admin',
        name: 'tag-admin',
        redirect: '/list/question-tag-manage',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '知识点标签', keepAlive: true, icon: 'tags', permission: ['question-admin'] },
        children: [
          {
            path: '/list/question-tag-manage',
            name: 'QuestionTagManage',
            hideChildrenInMenu: true,
            component: () => import('../views/list/QuestionTagManage'),
            meta: { title: '知识点标签管理', keepAlive: true, permission: ['question-admin'] }
          }
        ]
      },
      // list
      {
        path: '/list/exam-table-list',
        name: 'exam-table-list',
        component: PageView,
        redirect: '/list/exam-table-list',
        hideChildrenInMenu: true,
        meta: { title: '考试管理', icon: examAdmin, permission: ['exam-table-list'] },
        children: [
          {
            path: '/list/exam-table-list',
            name: 'ExamTableListWrapper',
            hideChildrenInMenu: true, // 强制显示 MenuItem 而不是 SubMenu
            component: () => import('../views/list/ExamTableList'),
            meta: { title: '考试列表', keepAlive: true, permission: ['exam-table-list'] }
          }
        ]
      },
      {
        path: '/exam-record-list',
        name: 'exam-record-list',
        redirect: '/list/exam-record-list',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '我的考试', keepAlive: true, icon: 'user', permission: ['exam-record-list'] },
        children: [
          {
            path: '/list/exam-record-list',
            name: 'ExamRecordList',
            component: () => import('../views/list/ExamRecordList'),
            meta: { title: '我参与过的考试列表', keepAlive: true, permission: ['exam-record-list'] }
          }
        ]
      },
      {
        path: '/wrong-question',
        name: 'wrong-question',
        redirect: '/list/wrong-question-book',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '错题本', keepAlive: true, icon: 'form', permission: ['exam-record-list'] },
        children: [
          {
            path: '/list/wrong-question-book',
            name: 'WrongQuestionBook',
            component: () => import('../views/list/WrongQuestionBook'),
            meta: { title: '错题本', keepAlive: true, permission: ['exam-record-list'] }
          }
        ]
      },
      {
        path: '/ai-chat',
        name: 'ai-chat',
        redirect: '/list/ai-chat',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: 'AI学习助手', keepAlive: true, icon: 'robot', permission: ['dashboard'] },
        children: [
          {
            path: '/list/ai-chat',
            name: 'AIChat',
            component: () => import('../views/list/AIChat'),
            meta: { title: 'AI学习助手', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/knowledge',
        name: 'knowledge',
        redirect: '/list/knowledge',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '考公知识库', keepAlive: true, icon: 'book', permission: ['dashboard'] },
        children: [
          {
            path: '/list/knowledge',
            name: 'KnowledgeBase',
            component: () => import('../views/list/KnowledgeBase'),
            meta: { title: '考公知识库', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/mindmap',
        name: 'mindmap',
        redirect: '/list/mindmap',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '思维导图', keepAlive: true, icon: 'branches', permission: ['dashboard'] },
        children: [
          {
            path: '/list/mindmap',
            name: 'MindMapPage',
            component: () => import('../views/list/MindMapPage'),
            meta: { title: '思维导图', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/wrong',
        name: 'wrong',
        redirect: '/list/wrong',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '错题本', keepAlive: true, icon: 'book', permission: ['dashboard'] },
        children: [
          {
            path: '/list/wrong',
            name: 'WrongQuestion',
            component: () => import('../views/list/WrongQuestion'),
            meta: { title: '错题本', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/statistics',
        name: 'statistics',
        redirect: '/list/statistics',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '学习进度', keepAlive: true, icon: 'line-chart', permission: ['dashboard'] },
        children: [
          {
            path: '/list/statistics',
            name: 'LearningStatistics',
            component: () => import('../views/list/LearningStatistics'),
            meta: { title: '学习进度', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/exam-record',
        name: 'exam-record',
        redirect: '/list/exam-record',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '考试记录', keepAlive: true, icon: 'file-done', permission: ['dashboard'] },
        children: [
          {
            path: '/list/exam-record',
            name: 'ExamRecordPage',
            component: () => import('../views/list/ExamRecordPage'),
            meta: { title: '考试记录', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/recommend',
        name: 'recommend',
        redirect: '/list/recommend',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '智能推荐', keepAlive: true, icon: 'bulb', permission: ['dashboard'] },
        children: [
          {
            path: '/list/recommend',
            name: 'RecommendPage',
            component: () => import('../views/list/RecommendPage'),
            meta: { title: '智能推荐', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/favorite',
        name: 'favorite',
        redirect: '/list/favorite',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '收藏题目', keepAlive: true, icon: 'star', permission: ['dashboard'] },
        children: [
          {
            path: '/list/favorite',
            name: 'FavoritePage',
            component: () => import('../views/list/FavoritePage'),
            meta: { title: '收藏题目', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/note',
        name: 'note',
        redirect: '/list/note',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '学习笔记', keepAlive: true, icon: 'file-text', permission: ['dashboard'] },
        children: [
          {
            path: '/list/note',
            name: 'NotePage',
            component: () => import('../views/list/NotePage'),
            meta: { title: '学习笔记', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/difficulty',
        name: 'difficulty',
        redirect: '/list/difficulty',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '难度分级', keepAlive: true, icon: 'bars', permission: ['dashboard'] },
        children: [
          {
            path: '/list/difficulty',
            name: 'DifficultyPage',
            component: () => import('../views/list/DifficultyPage'),
            meta: { title: '难度分级', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/checkin',
        name: 'checkin',
        redirect: '/list/checkin',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '每日打卡', keepAlive: true, icon: 'calendar', permission: ['dashboard'] },
        children: [
          {
            path: '/list/checkin',
            name: 'CheckInPage',
            component: () => import('../views/list/CheckInPage'),
            meta: { title: '每日打卡', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/mastery',
        name: 'mastery',
        redirect: '/list/mastery',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '知识点掌握度', keepAlive: true, icon: 'radar-chart', permission: ['dashboard'] },
        children: [
          {
            path: '/list/mastery',
            name: 'MasteryPage',
            component: () => import('../views/list/MasteryPage'),
            meta: { title: '知识点掌握度', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/search',
        name: 'search',
        redirect: '/list/search',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '搜索', keepAlive: true, icon: 'search', permission: ['dashboard'] },
        children: [
          {
            path: '/list/search',
            name: 'SearchPage',
            component: () => import('../views/list/SearchPage'),
            meta: { title: '搜索', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/plan',
        name: 'plan',
        redirect: '/list/plan',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '学习计划', keepAlive: true, icon: 'calendar', permission: ['dashboard'] },
        children: [
          {
            path: '/list/plan',
            name: 'PlanPage',
            component: () => import('../views/list/PlanPage'),
            meta: { title: '学习计划', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/rank',
        name: 'rank',
        redirect: '/list/rank',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '模考排行', keepAlive: true, icon: 'trophy', permission: ['dashboard'] },
        children: [
          {
            path: '/list/rank',
            name: 'RankPage',
            component: () => import('../views/list/RankPage'),
            meta: { title: '模考排行', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/import',
        name: 'import',
        redirect: '/list/import',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '批量导入', keepAlive: true, icon: 'upload', permission: ['dashboard'] },
        children: [
          {
            path: '/list/import',
            name: 'ImportPage',
            component: () => import('../views/list/ImportPage'),
            meta: { title: '批量导入', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/export',
        name: 'export',
        redirect: '/list/export',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '导出功能', keepAlive: true, icon: 'download', permission: ['dashboard'] },
        children: [
          {
            path: '/list/export',
            name: 'ExportPage',
            component: () => import('../views/list/ExportPage'),
            meta: { title: '导出功能', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/ai-enhance',
        name: 'aiEnhance',
        redirect: '/list/ai-enhance',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: 'AI增强', keepAlive: true, icon: 'robot', permission: ['dashboard'] },
        children: [
          {
            path: '/list/ai-enhance',
            name: 'AIEnhancePage',
            component: () => import('../views/list/AIEnhancePage'),
            meta: { title: 'AI增强', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      {
        path: '/settings',
        name: 'settings',
        redirect: '/list/settings',
        component: PageView,
        hideChildrenInMenu: true,
        meta: { title: '系统设置', keepAlive: true, icon: 'setting', permission: ['dashboard'] },
        children: [
          {
            path: '/list/settings',
            name: 'SettingsPage',
            component: () => import('../views/list/SettingsPage'),
            meta: { title: '系统设置', keepAlive: true, permission: ['dashboard'] }
          }
        ]
      },
      // account
      {
        path: '/account',
        component: RouteView,
        redirect: '/account/center',
        name: 'account',
        // 隐藏当前菜单，但是因为是需要的，所以不能删掉
        hidden: true,
        meta: { title: '个人页', icon: 'user', keepAlive: true, permission: ['user'] },
        children: [
          {
            path: '/account/settings',
            name: 'settings',
            component: () => import('../views/account/settings/Index'),
            meta: { title: '个人设置', hideHeader: true, permission: ['user'] },
            redirect: '/account/settings/base',
            hideChildrenInMenu: true,
            children: [
              {
                path: '/account/settings/base',
                name: 'BaseSettings',
                component: () => import('../views/account/settings/BaseSetting'),
                meta: { title: '基本设置', hidden: true, permission: ['user'] }
              },
              {
                path: '/account/settings/custom',
                name: 'CustomSettings',
                component: () => import('../views/account/settings/Custom'),
                meta: { title: '个性化设置', hidden: true, keepAlive: true, permission: ['user'] }
              }
            ]
          }
        ]
      }
    ]
  },
  {
    // 所有访问不到的路径最终都会落到404里
    path: '*', redirect: '/404', hidden: true
  }
]

/**
 * 基础路由，不在主菜单上展示，独立的路由
 * @type { *[] }
 */
export const constantRouterMap = [
  {
    path: '/user',
    component: UserLayout,
    redirect: '/user/login',
    hidden: true,
    children: [
      {
        path: 'login',
        name: 'login',
        component: () => import(/* webpackChunkName: "user" */ '../views/user/Login')
      },
      {
        path: 'register',
        name: 'register',
        component: () => import(/* webpackChunkName: "user" */ '../views/user/Register')
      },
      {
        path: 'register-result',
        name: 'registerResult',
        component: () => import(/* webpackChunkName: "user" */ '../views/user/RegisterResult')
      }
    ]
  },

  {
    path: '/test',
    component: BlankLayout,
    redirect: '/test/home',
    children: [
      {
        path: 'home',
        name: 'TestHome',
        component: () => import('../views/Home')
      },
      {
        path: 'note',
        name: 'NoteTest',
        component: () => import('@views/test/SummerNoteDemo')
      },
      {
        path: 'table',
        name: 'TableTest',
        component: () => import('@views/test/BootStrapTableDemo')
      }
    ]
  },

  {
    path: '/404',
    component: () => import(/* webpackChunkName: "fail" */ '../views/exception/404')
  },
  {
    path: '/exam/:id',
    component: () => import(/* webpackChunkName: "fail" */ '../views/list/ExamDetail')
  },
  {
    path: '/exam/record/:exam_id/:record_id',
    component: () => import(/* webpackChunkName: "fail" */ '../views/list/ExamRecordDetail')
  }
]
