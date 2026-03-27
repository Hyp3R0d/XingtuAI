import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import '../App.css';

const Dashboard: React.FC = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState<any>(null);

  useEffect(() => {
    // 获取统计数据
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      // 这里可以调用API获取统计数据
      // 暂时使用模拟数据
      setStats({
        totalTasks: 125,
        completedTasks: 110,
        runningTasks: 5,
        pendingTasks: 10
      });
    } catch (error) {
      console.error('获取统计数据失败:', error);
    }
  };

  return (
    <div className="dashboard">
      <h1>欢迎来到星图AI平台</h1>
      <div className="welcome-card">
        <h2>你好，{user?.username}！</h2>
        <p>积分余额: <span className="points">{user ? 100 : 0}</span></p>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <h3>总任务数</h3>
          <p className="stat-number">{stats?.totalTasks || 0}</p>
        </div>
        <div className="stat-card">
          <h3>已完成</h3>
          <p className="stat-number">{stats?.completedTasks || 0}</p>
        </div>
        <div className="stat-card">
          <h3>进行中</h3>
          <p className="stat-number">{stats?.runningTasks || 0}</p>
        </div>
        <div className="stat-card">
          <h3>待处理</h3>
          <p className="stat-number">{stats?.pendingTasks || 0}</p>
        </div>
      </div>

      <div className="actions-grid">
        <Link to="/submit-task" className="action-card">
          <h3>提交任务</h3>
          <p>创建新的AI生图/生视频任务</p>
        </Link>
        <Link to="/tasks" className="action-card">
          <h3>任务列表</h3>
          <p>查看历史任务和进度</p>
        </Link>
        <Link to="/admin" className={`action-card ${user?.role !== 'admin' ? 'disabled' : ''}`} 
              onClick={(e) => user?.role !== 'admin' && e.preventDefault()}>
          <h3>管理后台</h3>
          <p>管理员专用功能</p>
        </Link>
      </div>
    </div>
  );
};

export default Dashboard;