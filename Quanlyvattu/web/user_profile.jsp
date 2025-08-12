<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!-- user-profile.jsp -->
<div class="w-full mx-auto bg-white rounded-lg shadow-lg hover:shadow-2xl transition-shadow duration-200 relative z-10 p-6 space-y-6">

  <div class="flex justify-between items-center">
    <h2 class="text-2xl font-semibold">My Profile</h2>
    <div class="space-x-2">
      <a href="dashboard" class="px-3 py-1 bg-gray-200 rounded hover:bg-gray-300">Back</a>
      <a href="change-password" class="px-3 py-1 bg-gray-200 rounded hover:bg-gray-300">Change Password</a>
    </div>
  </div>

  <!-- Messages -->
  <c:if test="${not empty msgImage}">
    <div class="message msg p-3 bg-green-100 text-green-800 rounded shadow-inner">${msgImage}</div>
  </c:if>
  <c:if test="${not empty errorImage}">
    <div class="message err p-3 bg-red-100 text-red-800 rounded shadow-inner">${errorImage}</div>
  </c:if>
  <c:if test="${not empty msgProfile}">
    <div class="message msg p-3 bg-green-100 text-green-800 rounded shadow-inner">${msgProfile}</div>
  </c:if>
  <c:if test="${not empty errorProfile}">
    <div class="message err p-3 bg-red-100 text-red-800 rounded shadow-inner">${errorProfile}</div>
  </c:if>

  <form id="profileForm" method="post" enctype="multipart/form-data" class="space-y-6">

    <!-- Profile picture -->
    <div class="text-center">
      <label class="block font-semibold mb-2">Profile Picture</label>
      <img id="avatarPreview"
           src="${pageContext.request.contextPath}/assets/images/UserImage/${user.userImage}"
           class="w-32 h-32 rounded-full object-cover border mx-auto shadow-lg ring-4 ring-blue-400 transition-transform duration-300 hover:scale-105"/>
      <div id="uploadWrapper" class="mt-2 hidden">
        <button type="button" id="changePhotoBtn" class="px-3 py-1 bg-blue-500 text-white rounded hover:bg-blue-600 shadow">Change Photo</button>
        <input id="profileImage" type="file" name="profileImage" accept="image/*" class="hidden"/>
      </div>
    </div>

    <!-- Fields grid -->
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">

      <!-- Full Name -->
      <div class="p-4 bg-gray-50 rounded shadow-inner">
        <label class="block font-semibold mb-1">Full Name</label>
        <input id="fullName" name="fullName" type="text" value="${user.fullName}" class="w-full p-2 border rounded bg-gray-100" readonly required/>
      </div>

      <!-- Email -->
      <div class="p-4 bg-gray-50 rounded shadow-inner">
        <label class="block font-semibold mb-1">Email</label>
        <input type="email" value="${user.email}" class="w-full p-2 border rounded bg-gray-100" readonly/>
      </div>

      <!-- Phone -->
      <div class="p-4 bg-gray-50 rounded shadow-inner">
        <label class="block font-semibold mb-1">Phone</label>
        <input id="phone" name="phone" type="text" value="${user.phone}" class="w-full p-2 border rounded bg-gray-100" readonly/>
      </div>

      <!-- Date of Birth -->
      <div class="p-4 bg-gray-50 rounded shadow-inner">
        <label class="block font-semibold mb-1">Date of Birth</label>
        <input id="dateOfBirth" name="dateOfBirth" type="date" value="<fmt:formatDate value='${user.dateOfBirth}' pattern='yyyy-MM-dd'/>" class="w-full p-2 border rounded bg-gray-100" readonly/>
      </div>

      <!-- Gender -->
      <div class="p-4 bg-gray-50 rounded shadow-inner">
        <label class="block font-semibold mb-1">Gender</label>
        <select id="gender" name="gender" class="w-full p-2 border rounded bg-gray-100" disabled>
          <option value="">-- Select --</option>
          <option value="Nam" ${user.gender=='Nam'?'selected':''}>Male</option>
          <option value="Nữ" ${user.gender=='Nữ'?'selected':''}>Female</option>
        </select>
      </div>

      <!-- Address spanning two columns -->
      <div class="md:col-span-2 p-4 bg-gray-50 rounded shadow-inner">
        <label class="block font-semibold mb-1">Address</label>
        <textarea id="address" name="address" rows="3" class="w-full p-2 border rounded bg-gray-100" readonly>${user.address}</textarea>
      </div>

    </div>

    <!-- Global buttons below -->
    <div class="flex justify-end space-x-2">
      <button type="button" id="editBtn" class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 shadow">Edit</button>
      <button type="submit" id="saveBtn" class="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 shadow hidden">Save</button>
      <button type="reset" id="resetBtn" class="px-4 py-2 bg-gray-500 text-white rounded hover:bg-gray-600 shadow hidden">Reset</button>
    </div>

  </form>
</div>

<script>
  // Auto-hide messages after 3s
  document.querySelectorAll('.message').forEach(el => setTimeout(() => el.classList.add('hidden'), 3000));

  const editBtn = document.getElementById('editBtn'), saveBtn = document.getElementById('saveBtn'), resetBtn = document.getElementById('resetBtn'), form = document.getElementById('profileForm');
  const fields = ['fullName','phone','dateOfBirth','gender','address'];
  const uploadWrapper = document.getElementById('uploadWrapper');
  const changePhotoBtn = document.getElementById('changePhotoBtn');
  const profileImageInput = document.getElementById('profileImage');

  // Enable edit mode
  editBtn.addEventListener('click', () => {
    editBtn.classList.add('hidden'); saveBtn.classList.remove('hidden'); resetBtn.classList.remove('hidden');
    fields.forEach(id => {
      const el = document.getElementById(id);
      el.readOnly = false; el.classList.remove('bg-gray-100');
      if (el.tagName==='SELECT') el.disabled = false;
    });
    uploadWrapper.classList.remove('hidden');
  });

  // Reset form
  resetBtn.addEventListener('click', () => {
    form.reset(); editBtn.classList.remove('hidden'); saveBtn.classList.add('hidden'); resetBtn.classList.add('hidden');
    fields.forEach(id => {
      const el = document.getElementById(id);
      el.readOnly = true; el.classList.add('bg-gray-100');
      if (el.tagName==='SELECT') el.disabled = true;
    });
    uploadWrapper.classList.add('hidden');
    document.getElementById('avatarPreview').src = '${pageContext.request.contextPath}/assets/images/UserImage/${user.userImage}';
  });

  // Image preview
  changePhotoBtn.addEventListener('click', () => profileImageInput.click());
  profileImageInput.addEventListener('change', e => {
    const file = e.target.files[0]; if (!file) return;
    const reader = new FileReader(); reader.onload = () => document.getElementById('avatarPreview').src = reader.result;
    reader.readAsDataURL(file);
  });
</script>
