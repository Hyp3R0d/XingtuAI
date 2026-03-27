import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import '../App.css';

interface Task {
  id: number;
  taskId: string;
  taskType: number;
  status: number;
  priority: number;
  costPoints: number;
  resultUrl?: string;
  failureReason?: string;
  createTime: string;
}

const TaskList: React.FC = () => {
  const { user } = useAuth();
  const [tasks, setTasks] = useState<Task[]>([]);
  const [loading, setLoading] = useState(true);
  const [filterStatus, setFilterStatus] = useState<number | null>(null);

  useEffect(() => {
    fetchTasks();
  }, [filterStatus]);

  const fetchTasks = async () => {
    try {
      setLoading(true);
      // 模拟API调用
      // 在实际应用中，这里应该调用API获取任务列表
      setTimeout(() => {
        const mockTasks: Task[] = [
          {
            id: 1,
            taskId: 'TASK_20231201000001',
            taskType: 1,
            status: 3, // 成功
            priority: 1,
            costPoints: 10,
            resultUrl: 'https://via.placeholder.com/300x300',
            createTime: '2023-12-01 10:30:00'
          },
          {
            id: 2,
            taskId: 'TASK_20231201000002',
            taskType: 2,
            status: 2, // 执行中
            priority: 2,
            costPoints: 15,
            createTime: '2023-12-01 11:00:00'
          },
          {
            id: 3,
            taskId: 'TASK_20231201000003',
            taskType: 1,
            status: 4, // 失败
            priority: 0,
            costPoints: 10,
            failureReason: '模型加载失败',
            createTime: '2023-12-01 11:15:00'
          }
        ];
        setTasks(mockTasks);
        setLoading(false);
      }, 500);
    } catch (error) {
      console.error('获取任务列表失败:', error);
      setLoading(false);
    }
  };

  const getStatusText = (status: number) => {
    switch (status) {
      case 0: return '待处理';
      case 1: return '排队中';
      case 2: return '执行中';
      case 3: return '成功';
      case 4: return '失败';
      case 5: return '已取消';
      default: return '未知';
    }
  };

  const getTaskTypeText = (type: number) => {
    switch (type) {
      case 1: return '文生图';
      case 2: return '图生图';
      case 3: return '姿势生图';
      case 4: return '图片高清修复';
      case 5: return '文生视频';
      case 6: return '图生视频';
      default: return '未知';
    }
  };

  const getStatusColor = (status: number) => {
    switch (status) {
      case 3: return 'green';
      case 2: return 'orange';
      case 4: return 'red';
      case 5: return 'gray';
      default: return 'blue';
    }
  };

  return (
    <div className="task-list">
      <h1>我的任务</h1>
      
      <div className="filters">
        <select 
          value={filterStatus ?? ''} 
          onChange={(e) => setFilterStatus(e.target.value ? parseInt(e.target.value) : null)}
        >
          <option value="">所有状态</option>
          <option value="0">待处理</option>
          <option value="1">排队中</option>
          <option value="2">执行中</option>
          <option value="3">成功</option>
          <option value="4">失败</option>
          <option value="5">已取消</option>
        </select>
      </div>

      {loading ? (
        <div className="loading">加载中...</div>
      ) : (
        <div className="tasks-grid">
          {tasks.map(task => (
            <div key={task.id} className="task-card">
              <div className="task-header">
                <h3>{task.taskId}</h3>
                <span 
                  className="status-badge" 
                  style={{ backgroundColor: getStatusColor(task.status) }}
                >
                  {getStatusText(task.status)}
                </span>
              </div>
              
              <div className="task-info">
                <p><strong>任务类型:</strong> {getTaskTypeText(task.taskType)}</p>
                <p><strong>优先级:</strong> {['低', '中', '高'][task.priority]}</p>
                <p><strong>消耗积分:</strong> {task.costPoints}</p>
                <p><strong>创建时间:</strong> {task.createTime}</p>
                
                {task.resultUrl && (
                  <div className="result-preview">
                    <p><strong>结果预览:</strong></p>
                    <img src={task.resultUrl} alt="任务结果" />
                  </div>
                )}
                
                {task.failureReason && (
                  <div className="failure-reason">
                    <p><strong>失败原因:</strong> {task.failureReason}</p>
                  </div>
                )}
              </div>
              
              <div className="task-actions">
                {task.status === 4 && (
                  <button className="btn btn-secondary">重试任务</button>
                )}
                {(task.status === 0 || task.status === 1) && (
                  <button className="btn btn-danger">取消任务</button>
                )}
              </div>
            </div>
          ))}
          
          {tasks.length === 0 && (
            <div className="no-tasks">
              <p>暂无任务</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default TaskList;