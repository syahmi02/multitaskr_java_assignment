const CSRF_PARAM = '_csrf';

$(document).ready(function(){
    const csrfToken = $('#list-container').data('csrf');

    // jquery-3.7.1.slim.min.js is the build used on this page, and slim drops
    // the ajax module entirely - $.get/$.post do not exist on it. That used to
    // throw as soon as the page loaded, before the click handlers below ever
    // got registered, which is why nothing on the page appeared to work.
    function loadTasks()
    {
        fetch('Tasks', {credentials: 'same-origin'})
            .then(function(res){
                if (res.status === 401) {
                    // The session expired while the page was open
                    window.location = 'main.jsp';
                    return '';
                }
                return res.text();
            })
            .then(function(html){
                $('#list-container').html(html);
            });
    }

    function post(params)
    {
        params[CSRF_PARAM] = csrfToken;
        fetch('Tasks', {
            method: 'POST',
            credentials: 'same-origin',
            body: new URLSearchParams(params)
        }).then(loadTasks);
    }

    function addTask()
    {
        let text = $('#input-box').val().trim();
        if(text === '')
        {
            alert("You need to add something to your list!");
        }
        else
        {
            post({action: 'add', text: text});
        }
        $('#input-box').val('');
    }

    // Restore whatever was on the list last visit
    loadTasks();

    $('#addlist').click(function()
    {
        addTask();
    });

    $('#input-box').keypress(function(e)
    {
        if(e.which === 13)
        {
            addTask();
        }
    });

    $('#list-container').on('click', function(e) {
        let li = $(e.target).closest('li');
        if (!li.length) {
            return;
        }
        let id = li.attr('data-id');

        if ($(e.target).prop('tagName') === 'SPAN') {
            post({action: 'delete', id: id});
        } else if ($(e.target).prop('tagName') === 'LI') {
            post({action: 'toggle', id: id});
        }
    });
});
