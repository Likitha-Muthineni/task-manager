import { useState, useEffect } from 'react';
import { taskAPI } from '../../services/api';
import TaskCard from './TaskCard';
import TaskForm from './TaskForm';
import TaskStatistics from './TaskStatistics';
import Navbar from '../layout/Navbar';
import Loading from '../common/Loading';

const Dashboard = () => {
  const [tasks, setTasks] = useState([]);
  const [statistics, setStatistics] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingTask, setEditingTask] = useState(null);
  const [filter, setFilter] = useState('ALL');
  const [searchTerm, setSearchTerm] = useState('');

  useEffect(() => {
    fetchTasks();
    fetchStatistics();
  }, []);

  const fetchTasks = async () => {
    try {
      const response = await taskAPI.getAllTasks();
      setTasks(response.data.data);
    } catch (error) {
      console.error('Error fetching tasks:', error);
    } finally {
      setLoading(false);
    }
  };

  const fetchStatistics = async () => {
    try {
      const response = await taskAPI.getStatistics();
      setStatistics(response.data.data);
    } catch (error) {
      console.error('Error fetching statistics:', error);
    }
  };

  const handleCreateTask = () => {
    setEditingTask(null);
    setShowForm(true);
  };

  const handleEditTask = (task) => {
    setEditingTask(task);
    setShowForm(true);
  };

  const handleDeleteTask = async (taskId) => {
    if (window.confirm('Are you sure you want to delete this task?')) {
      try {
        await taskAPI.deleteTask(taskId);
        fetchTasks();
        fetchStatistics();
      } catch (error) {
        console.error('Error deleting task:', error);
      }
    }
  };

  const handleToggleComplete = async (task) => {
    try {
      if (task.status === 'COMPLETED') {
        await taskAPI.markAsPending(task.id);
      } else {
        await taskAPI.markAsCompleted(task.id);
      }
      fetchTasks();
      fetchStatistics();
    } catch (error) {
      console.error('Error updating task:', error);
    }
  };

  const handleFormClose = (refresh) => {
    setShowForm(false);
    setEditingTask(null);
    if (refresh) {
      fetchTasks();
      fetchStatistics();
    }
  };

  const handleSearch = async (e) => {
    const keyword = e.target.value;
    setSearchTerm(keyword);
    
    if (keyword.trim() === '') {
      fetchTasks();
    } else {
      try {
        const response = await taskAPI.searchTasks(keyword);
        setTasks(response.data.data);
      } catch (error) {
        console.error('Error searching tasks:', error);
      }
    }
  };

  const handleFilterChange = async (newFilter) => {
    setFilter(newFilter);
    
    if (newFilter === 'ALL') {
      fetchTasks();
    } else {
      try {
        const response = await taskAPI.filterByStatus(newFilter);
        setTasks(response.data.data);
      } catch (error) {
        console.error('Error filtering tasks:', error);
      }
    }
  };

  const getPriorityColor = (priority) => {
    const colors = {
      LOW: 'bg-green-100 text-green-800',
      MEDIUM: 'bg-yellow-100 text-yellow-800',
      HIGH: 'bg-orange-100 text-orange-800',
      URGENT: 'bg-red-100 text-red-800',
    };
    return colors[priority] || colors.MEDIUM;
  };

  if (loading) {
    return <Loading />;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Statistics */}
        {statistics && <TaskStatistics statistics={statistics} />}

        {/* Controls */}
        <div className="bg-white rounded-xl shadow-md p-6 mb-8">
          <div className="flex flex-col md:flex-row justify-between items-center gap-4">
            <div className="flex-1 w-full md:w-auto">
              <input
                type="text"
                placeholder="Search tasks..."
                className="input"
                value={searchTerm}
                onChange={handleSearch}
              />
            </div>
            
            <div className="flex gap-2 flex-wrap">
              <button
                onClick={() => handleFilterChange('ALL')}
                className={`px-4 py-2 rounded-lg font-medium ${
                  filter === 'ALL' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700'
                }`}
              >
                All
              </button>
              <button
                onClick={() => handleFilterChange('PENDING')}
                className={`px-4 py-2 rounded-lg font-medium ${
                  filter === 'PENDING' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700'
                }`}
              >
                Pending
              </button>
              <button
                onClick={() => handleFilterChange('IN_PROGRESS')}
                className={`px-4 py-2 rounded-lg font-medium ${
                  filter === 'IN_PROGRESS' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700'
                }`}
              >
                In Progress
              </button>
              <button
                onClick={() => handleFilterChange('COMPLETED')}
                className={`px-4 py-2 rounded-lg font-medium ${
                  filter === 'COMPLETED' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700'
                }`}
              >
                Completed
              </button>
            </div>

            <button
              onClick={handleCreateTask}
              className="btn btn-primary whitespace-nowrap"
            >
              + Add Task
            </button>
          </div>
        </div>

        {/* Tasks Grid */}
        {tasks.length === 0 ? (
          <div className="text-center py-12">
            <h3 className="text-2xl font-semibold text-gray-700 mb-2">No tasks found</h3>
            <p className="text-gray-500">Create your first task to get started!</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {tasks.map((task) => (
              <TaskCard
                key={task.id}
                task={task}
                onEdit={handleEditTask}
                onDelete={handleDeleteTask}
                onToggleComplete={handleToggleComplete}
                getPriorityColor={getPriorityColor}
              />
            ))}
          </div>
        )}
      </div>

      {/* Task Form Modal */}
      {showForm && (
        <TaskForm
          task={editingTask}
          onClose={handleFormClose}
        />
      )}
    </div>
  );
};

export default Dashboard;