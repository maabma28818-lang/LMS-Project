// static/js/app.js
(function(){
  // helpers
  function escapeHtml(s){ if (!s) return ''; return s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }

  // load books: admin=true to show admin controls (edit/delete)
  async function loadBooks(admin=false) {
    const res = await fetch('/api/books');
    const books = await res.json();
    const container = document.getElementById('books');
    if (!container) return;
    container.innerHTML = '';
    books.forEach(b => {
      const div = document.createElement('div');
      div.className = 'book-card';
      div.innerHTML = `<h3>${escapeHtml(b.title)}</h3>
        <p class="small">Author: ${escapeHtml(b.author)}</p>
        <p class="small">Genre: ${escapeHtml(b.genre)}</p>
        <p class="small">Year: ${b.publicationYear}</p>
        <p class="small">Available: ${b.available}</p>
        <div class="actions"></div>`;
      const actions = div.querySelector('.actions');

      if (admin) {
        // Delete
        const del = document.createElement('button');
        del.innerText = 'Delete';
        del.onclick = async ()=> {
          if (!confirm('Delete this book?')) return;
          await fetch('/api/books?id='+b.id,{method:'DELETE'});
          loadBooks(true);
        };
        actions.appendChild(del);

        // Edit (quick prompt-based)
        const edit = document.createElement('button');
        edit.innerText = 'Edit';
        edit.onclick = async ()=> {
          const newTitle = prompt('Title', b.title);
          if (newTitle === null) return;
          const newAuthor = prompt('Author', b.author);
          const newGenre = prompt('Genre', b.genre);
          const newYear = prompt('Publication Year', b.publicationYear);
          const newQty = prompt('Quantity', b.quantity);
          const payload = new URLSearchParams({
            action: 'update',
            id: b.id,
            title: newTitle,
            author: newAuthor || '',
            genre: newGenre || '',
            publication_year: newYear || '0',
            quantity: newQty || '1',
            available: newQty || '1'
          }).toString();
          const r = await fetch('/api/books', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body: payload});
          const j = await r.json();
          if (j.ok) loadBooks(true); else alert('Update failed');
        };
        actions.appendChild(edit);
      }

      container.appendChild(div);
    });
  }

  // load borrowers list into #borrowersList
  async function loadBorrowers(){
    const res = await fetch('/api/borrowers');
    const list = await res.json();
    const container = document.getElementById('borrowersList');
    if (!container) return;
    container.innerHTML = '';
    list.forEach(r => {
      const div = document.createElement('div');
      div.className = 'card';
      div.innerHTML = `<p><strong>${escapeHtml(r.borrowerName)}</strong> | Book: ${escapeHtml(r.bookTitle)} (ID:${r.bookId})</p>
        <p class="small">Date: ${r.borrowDatetime} | Copies: ${r.copies}</p>
        <p class="small">Notes: ${escapeHtml(r.notes)}</p>
        <div class="actions"></div>`;
      const actions = div.querySelector('.actions');

      // Edit
      const edit = document.createElement('button'); edit.innerText = 'Edit';
      edit.onclick = async ()=> {
        const newName = prompt('Borrower name', r.borrowerName);
        if (newName === null) return;
        const newBookId = prompt('Book ID', r.bookId);
        const newBookTitle = prompt('Book Title', r.bookTitle);
        const newCopies = prompt('Copies', r.copies);
        const newDate = prompt('Date (yyyy-MM-dd HH:mm:ss)', r.borrowDatetime);
        const payload = new URLSearchParams({
          action: 'update',
          id: r.id,
          borrower_name: newName,
          book_id: newBookId,
          book_title: newBookTitle,
          borrow_datetime: newDate,
          copies: newCopies,
          notes: r.notes || ''
        }).toString();
        const res = await fetch('/api/borrowers', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body: payload});
        const j = await res.json();
        if (j.ok) loadBorrowers(); else alert('Update failed');
      };
      actions.appendChild(edit);

      // Delete
      const del = document.createElement('button'); del.innerText = 'Delete';
      del.onclick = async ()=> {
        if (!confirm('Delete record?')) return;
        const payload = new URLSearchParams({action:'delete', id: r.id}).toString();
        const res = await fetch('/api/borrowers', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body: payload});
        const j = await res.json();
        if (j.ok) loadBorrowers(); else alert('Delete failed');
      };
      actions.appendChild(del);

      container.appendChild(div);
    });
  }

  // record borrow from form (borrowers.html will call this)
  async function recordBorrow(formElement) {
    const body = new URLSearchParams(new FormData(formElement)).toString();
    const res = await fetch('/api/borrow', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body});
    const j = await res.json();
    return j;
  }

  // login (admin)
  async function login(formElement) {
    const body = new URLSearchParams(new FormData(formElement)).toString();
    const res = await fetch('/api/login', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body});
    const j = await res.json();
    return j;
  }

  function logout(){
    localStorage.removeItem('username');
    localStorage.removeItem('role');
    location.href = '/';
  }

  // expose functions
  window.app = {
    loadBooks,
    loadBorrowers,
    recordBorrow,
    login,
    logout
  };
})();